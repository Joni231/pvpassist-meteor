package de.pvpassist.meteor;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** Erkennung der Items, mit denen die Mod arbeitet. */
public final class Kit {
	private Kit() {
	}

	public static int ench(ItemStack stack, ResourceKey<Enchantment> key) {
		if (stack.isEmpty()) return 0;
		for (Object2IntMap.Entry<Holder<Enchantment>> e : stack.getEnchantments().entrySet()) {
			if (e.getKey().is(key)) return e.getIntValue();
		}
		return 0;
	}

	public static boolean sword(ItemStack s) {
		return s.is(ItemTags.SWORDS);
	}

	public static boolean axe(ItemStack s) {
		return s.is(ItemTags.AXES);
	}

	public static boolean mace(ItemStack s) {
		return s.getItem() instanceof MaceItem;
	}

	public static boolean breachMace(ItemStack s) {
		return mace(s) && ench(s, Enchantments.BREACH) > 0;
	}

	public static boolean densityMace(ItemStack s) {
		return mace(s) && ench(s, Enchantments.DENSITY) > 0;
	}

	public static boolean spear(ItemStack s) {
		return s.is(ItemTags.SPEARS);
	}

	public static boolean lungeSpear(ItemStack s) {
		return spear(s) && ench(s, Enchantments.LUNGE) > 0;
	}

	public static boolean totem(ItemStack s) {
		return s.is(Items.TOTEM_OF_UNDYING);
	}

	public static boolean gapple(ItemStack s) {
		return s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE);
	}

	public static boolean godApple(ItemStack s) {
		return s.is(Items.ENCHANTED_GOLDEN_APPLE);
	}

	public static boolean normalApple(ItemStack s) {
		return s.is(Items.GOLDEN_APPLE);
	}

	public static boolean waterBucket(ItemStack s) {
		return s.is(Items.WATER_BUCKET);
	}

	public static boolean emptyBucket(ItemStack s) {
		return s.is(Items.BUCKET);
	}

	public static boolean cobweb(ItemStack s) {
		return s.is(Items.COBWEB);
	}

	public static boolean elytra(ItemStack s) {
		return s.has(DataComponents.GLIDER);
	}

	public static boolean chestplate(ItemStack s) {
		if (s.isEmpty() || s.has(DataComponents.GLIDER)) return false;
		var eq = s.get(DataComponents.EQUIPPABLE);
		return eq != null && eq.slot() == EquipmentSlot.CHEST;
	}

	public static boolean pearl(ItemStack s) {
		return s.is(Items.ENDER_PEARL);
	}

	public static boolean rocket(ItemStack s) {
		return s.is(Items.FIREWORK_ROCKET);
	}

	public static boolean windCharge(ItemStack s) {
		return s.is(Items.WIND_CHARGE);
	}

	public static boolean flameBow(ItemStack s) {
		return s.is(Items.BOW) && ench(s, Enchantments.FLAME) > 0;
	}

	public static boolean arrow(ItemStack s) {
		return s.is(Items.ARROW) || s.is(Items.SPECTRAL_ARROW) || s.is(Items.TIPPED_ARROW);
	}

	public static boolean rail(ItemStack s) {
		return s.is(Items.RAIL) || s.is(Items.POWERED_RAIL) || s.is(Items.DETECTOR_RAIL) || s.is(Items.ACTIVATOR_RAIL);
	}

	public static boolean tntCart(ItemStack s) {
		return s.is(Items.TNT_MINECART);
	}

	/** Waffen/Werkzeuge, die einen eigenen (langsameren) Angriffs-Cooldown haben. */
	public static boolean weaponLike(ItemStack s) {
		return sword(s) || axe(s) || mace(s) || spear(s) || s.is(Items.TRIDENT)
			|| s.is(ItemTags.PICKAXES) || s.is(ItemTags.SHOVELS) || s.is(ItemTags.HOES);
	}

	/** Wie wichtig ein Hotbar-Platz ist. Der unwichtigste wird bei Bedarf ins Inventar getauscht. */
	public static int keepValue(ItemStack s) {
		if (s.isEmpty()) return -1;
		if (sword(s)) return 100;
		if (totem(s)) return 95;
		if (axe(s) || mace(s)) return 90;
		if (gapple(s)) return 85;
		if (spear(s)) return 80;
		if (waterBucket(s)) return 70;
		if (s.is(Items.ENDER_PEARL)) return 65;
		if (cobweb(s)) return 60;
		if (elytra(s) || chestplate(s) || rocket(s) || windCharge(s)) return 50;
		if (s.is(Items.BOW) || tntCart(s) || rail(s)) return 45;
		if (s.has(DataComponents.FOOD)) return 30;
		return 10; // Bloecke & Rest
	}
}
