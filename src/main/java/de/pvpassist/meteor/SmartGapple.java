package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;
import java.util.function.Predicate;

/**
 * Smart-Gapple + Essen.
 *  1. Notfall (gleich tot, kein Totem-Schutz): sofort Goldapfel, egal was los ist.
 *  2. Im Kampf IMMER oben bleiben: Absorption weg oder >2 Herzen fehlen
 *     -> in der naechsten ruhigen Sekunde ein Goldapfel (nicht auf Saettigung warten).
 *  3. Nichts los: mit normalem Essen ganz voll essen (Hunger + Saettigung), Goldaepfel bleiben fuer den Kampf.
 * Immer genau EIN Stueck pro Durchgang - sobald es gegessen ist, wird sofort losgelassen.
 */
public final class SmartGapple {
	private static final String OWNER = "gapple";
	/** Essen, das die Mod nie von selbst isst. */
	private static final Set<Item> NEVER = Set.of(
		Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.CHORUS_FRUIT, Items.ROTTEN_FLESH,
		Items.SPIDER_EYE, Items.POISONOUS_POTATO, Items.PUFFERFISH, Items.SUSPICIOUS_STEW
	);

	private static boolean eating = false;
	private static boolean calmMeal = false;
	private static boolean sawUsing = false;
	private static Predicate<ItemStack> what = s -> false;
	private static int ticks = 0, startCount = 0, prevSlot = -1, cooldown = 0;

	private SmartGapple() {
	}

	public static void stop() {
		Minecraft mc = Minecraft.getInstance();
		if (eating) {
			mc.options.keyUse.setDown(false);
			if (mc.player != null && mc.player.isUsingItem() && what.test(mc.player.getUseItem()))
				mc.gameMode.releaseUsingItem(mc.player);
			if (prevSlot >= 0 && mc.player != null) Inv.select(prevSlot);
		}
		eating = false;
		calmMeal = false;
		prevSlot = -1;
		PvpAssist.release(OWNER);
	}

	public static void tick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;

		if (eating) {
			ticks++;
			boolean using = p.isUsingItem() && what.test(p.getUseItem());
			if (using) sawUsing = true;
			boolean eaten = Inv.count(what) < startCount;
			boolean finished = (sawUsing && !using) || eaten;
			boolean neverStarted = !sawUsing && ticks > 4;
			// Beim Voll-Essen in Ruhe: sofort aufhoeren, wenn es ernst wird
			boolean danger = calmMeal && (Targets.nearest(12) != null || p.hurtTime > 0);
			if (finished || neverStarted || danger || ticks > 60) {
				stop(); // laesst im selben Tick los -> kein zweites Stueck
				cooldown = calmMeal ? 6 : 10;
				return;
			}
			mc.options.keyUse.setDown(true); // Rechtsklick gedrueckt halten
			return;
		}

		if (cooldown > 0) {
			cooldown--;
			return;
		}
		if (PvpAssist.busy() || p.isUsingItem() || p.isCreative()) return;

		float hp = p.getHealth();
		float max = p.getMaxHealth();
		float abs = p.getAbsorptionAmount();
		float total = hp + abs;
		boolean totemInHand = Kit.totem(p.getOffhandItem());
		int totems = Inv.count(Kit::totem);

		Player enemy = Targets.nearest(12);
		double dist = enemy == null ? 99 : p.distanceTo(enemy);

		// 1. Notfall
		if ((total <= 6 && totems == 0) || (total <= 4 && !totemInHand)) {
			if (start(Kit::godApple, Kit::normalApple, false)) return;
		}

		if (enemy != null) {
			// 2. Im Kampf: immer oben bleiben
			boolean needHeal = abs <= 0 || hp <= max - 4;
			boolean calm = dist > 4.0 || (p.hurtTime > 0 && dist > 2.8);
			if (needHeal && calm) start(Kit::normalApple, Kit::godApple, false);
			return;
		}

		// 3. Nichts los
		if (hp <= max - 8 && abs <= 0 && start(Kit::normalApple, Kit::godApple, false)) return;
		FoodData fd = p.getFoodData();
		int food = fd.getFoodLevel();
		float sat = fd.getSaturationLevel();
		if (food < 20 && (food <= 18 || sat < 12)) {
			Item best = bestFood();
			if (best != null) start(s -> s.is(best), s -> false, true);
		}
	}

	/** Essen mit der meisten Saettigung (danach Naehrwert). null = nichts da. */
	private static Item bestFood() {
		Item best = null;
		float bestScore = -1;
		for (int i = 0; i < 36; i++) {
			ItemStack s = Inv.get(i);
			if (s.isEmpty() || NEVER.contains(s.getItem())) continue;
			FoodProperties f = s.get(DataComponents.FOOD);
			if (f == null) continue;
			float score = f.saturation() * 2f + f.nutrition();
			if (score > bestScore) {
				bestScore = score;
				best = s.getItem();
			}
		}
		return best;
	}

	private static boolean start(Predicate<ItemStack> first, Predicate<ItemStack> second, boolean calm) {
		Minecraft mc = Minecraft.getInstance();
		if (!PvpAssist.claim(OWNER)) return false;
		Predicate<ItemStack> pick = first;
		int slot = Inv.obtain(first);
		if (slot < 0) {
			pick = second;
			slot = Inv.obtain(second);
		}
		if (slot < 0) {
			PvpAssist.release(OWNER);
			return false;
		}
		what = pick;
		startCount = Inv.count(pick);
		prevSlot = Inv.selected();
		Inv.select(slot);
		mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
		mc.options.keyUse.setDown(true);
		eating = true;
		calmMeal = calm;
		sawUsing = false;
		ticks = 0;
		return true;
	}
}
