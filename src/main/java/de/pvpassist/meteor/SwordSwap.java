package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Du schlaegst mit dem Schwert - egal worauf (Spieler, Mobs, alle Entities). Im Moment des Treffers wird per Attribute Swapping gewechselt:
 *  - Gegner blockt          -> Axt (Schild wird deaktiviert)
 *  - du faellst (>1,5 Bl.)  -> Density-Mace (sonst normaler Mace)
 *  - sonst                  -> Breach-Mace
 * Danach geht es noch im selben Tick zurueck aufs Schwert.
 */
public final class SwordSwap {
	/** Waehrend Elytra-Mace macht der Ablauf die Wechsel selbst. */
	public static boolean bypass = false;
	private static int restore = -1;

	private SwordSwap() {
	}

	public static void beforeAttack(Entity target) {
		restore = -1;
		TargetHud.hit(target);
		if (!PvpAssist.enabled || bypass || PvpAssist.busy() || !Features.on(Features.F.SWORD_SWAP)) return;
		LocalPlayer p = Minecraft.getInstance().player;
		if (p == null) return;

		ItemStack held = p.getMainHandItem();
		boolean sword = Kit.sword(held);
		boolean mace = Kit.mace(held);
		if (!sword && !mace) return; // mit Axt, Speer usw. schlaegst du bewusst - da mischt sich nichts ein

		boolean falling = p.fallDistance > 1.5 && !p.isFallFlying();
		int slot = -1;
		if (target instanceof LivingEntity living && living.isBlocking()) {
			slot = Inv.obtain(Kit::axe);
		} else if (falling) {
			if (!Kit.densityMace(held)) {
				slot = Inv.obtain(Kit::densityMace);
				if (slot < 0 && !mace) slot = Inv.obtain(Kit::mace);
			}
		} else if (sword) {
			slot = Inv.obtain(Kit::breachMace);
		}

		int sel = Inv.selected();
		if (slot < 0 || slot == sel) return;
		restore = sel;
		Inv.select(slot);
	}

	public static void afterAttack() {
		if (restore >= 0) {
			Inv.select(restore);
			restore = -1;
		}
	}
}
