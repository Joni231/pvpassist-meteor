package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

/**
 * Selbst loeschen: brennst du, wird Wasser unter dich gesetzt und kurz danach wieder aufgenommen.
 * Ausserdem die Landehilfe (Wasser-Clutch), die der Elytra-Mace-Ablauf nutzt, wenn der Treffer verfehlt.
 */
public final class Extinguish {
	private static int pickupIn = -1;
	private static int cooldown = 0;

	private Extinguish() {
	}

	public static void tick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;

		if (pickupIn >= 0) {
			if (--pickupIn <= 0) {
				// Wasser wieder einsammeln
				if (p.isInWater() || mc.level.getFluidState(p.blockPosition()).isSource())
					Place.useLookingDown(Kit::emptyBucket);
				pickupIn = -1;
				cooldown = 10;
			}
			return;
		}
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		if (PvpAssist.busy() || !Features.on(Features.F.EXTINGUISH)) return;
		if (!p.isOnFire() || p.isInWater() || p.isInLava() || p.isFallFlying()) return;
		if (p.hasEffect(MobEffects.FIRE_RESISTANCE)) return;
		if (mc.level.dimension() == Level.NETHER) return; // Wasser verdampft dort
		if (!p.onGround()) return;
		if (!placeWater()) return;
		pickupIn = 4;
	}

	/** Wasser direkt unter die Fuesse. */
	private static boolean placeWater() {
		LocalPlayer p = Minecraft.getInstance().player;
		BlockPos feet = p.blockPosition();
		if (!Place.free(feet) || !Place.solid(feet.below())) return false;
		return Place.useLookingDown(Kit::waterBucket);
	}

	/**
	 * Wasser-Clutch beim Fallen: setzt Wasser auf den Boden, sobald er in Reichweite ist.
	 * true = Wasser wurde gesetzt.
	 */
	public static boolean clutch() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		if (pickupIn >= 0 || p.isInWater() || p.isFallFlying()) return false;
		if (mc.level.dimension() == Level.NETHER) return false;
		if (!Inv.has(Kit::waterBucket)) return false;
		BlockPos ground = Place.groundBelow(6);
		if (ground == null) return false;
		double eyeToGround = p.getEyeY() - (ground.getY() + 1.0);
		if (eyeToGround > Place.reach() - 0.3) return false;
		if (!Place.free(ground.above())) return false;
		if (!Place.useLookingDown(Kit::waterBucket)) return false;
		pickupIn = 8;
		return true;
	}
}
