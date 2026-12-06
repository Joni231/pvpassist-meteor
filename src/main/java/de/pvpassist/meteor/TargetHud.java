package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Kleine Anzeige rechts neben dem Fadenkreuz:
 * Name, Leben (+ gelbe Absorption bei Spielern) und Haltbarkeit jedes Ruestungsteils in %.
 * Ziel = was du anschaust, sonst das, was du zuletzt geschlagen hast (6 s), sonst der naechste Spieler.
 */
public final class TargetHud {
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final String[] ARMOR_NAME = {"Helm", "Brust", "Hose", "Schuhe"};

	private static LivingEntity lastHit = null;
	private static long lastHitTime = 0;

	private TargetHud() {
	}

	/** Vom Schwert-Swap aufgerufen, damit das geschlagene Ziel angezeigt bleibt. */
	public static void hit(net.minecraft.world.entity.Entity e) {
		if (e instanceof LivingEntity le) {
			lastHit = le;
			lastHitTime = System.currentTimeMillis();
		}
	}

	private static LivingEntity target() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le && Targets.validAny(le)) return le;
		if (lastHit != null && Targets.validAny(lastHit) && System.currentTimeMillis() - lastHitTime < 6000
			&& mc.player.distanceTo(lastHit) < 32) return lastHit;
		return Targets.nearest(12);
	}

	public static void render(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		if (!PvpAssist.enabled || !Features.on(Features.F.TARGET_HUD) || mc.player == null || mc.level == null || mc.gui.screen() != null) return;
		LivingEntity t = target();
		if (t == null) return;

		Font font = mc.font;
		int x = g.guiWidth() / 2 + 14;
		int y = g.guiHeight() / 2 - 22;
		int line = 10;

		g.text(font, t.getName().getString(), x, y, 0xFFFFFFFF);
		y += line;

		float hp = t.getHealth();
		float max = t.getMaxHealth();
		String hpText = String.format("❤ %.1f / %.0f", hp / 2f, max / 2f);
		int hpColor = hp > max * 0.6f ? 0xFF55FF55 : hp > max * 0.3f ? 0xFFFFFF55 : 0xFFFF5555;
		g.text(font, hpText, x, y, hpColor);
		if (t instanceof Player pl && pl.getAbsorptionAmount() > 0) {
			g.text(font, String.format(" +%.1f", pl.getAbsorptionAmount() / 2f), x + font.width(hpText), y, 0xFFFFAA00);
		}
		y += line;

		for (int i = 0; i < ARMOR.length; i++) {
			ItemStack s = t.getItemBySlot(ARMOR[i]);
			if (s.isEmpty()) continue;
			String txt;
			int color;
			if (s.isDamageableItem() && s.getMaxDamage() > 0) {
				int pct = Math.round((s.getMaxDamage() - s.getDamageValue()) * 100f / s.getMaxDamage());
				txt = ARMOR_NAME[i] + " " + pct + "%";
				color = pct > 50 ? 0xFF55FF55 : pct > 20 ? 0xFFFFFF55 : 0xFFFF5555;
			} else {
				txt = ARMOR_NAME[i] + " -";
				color = 0xFFAAAAAA;
			}
			g.text(font, txt, x, y, color);
			y += line;
		}
	}
}
