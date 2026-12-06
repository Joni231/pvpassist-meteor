package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Cobweb nur in passenden Momenten (um den Vorrat zu schonen):
 *  - der Gegner flieht,
 *  - der Gegner isst gerade,
 *  - du ziehst dich mit wenig Leben zurueck.
 * Danach mindestens 3 Sekunden Pause.
 */
public final class WebAssist {
	private static int cooldown = 0;
	private static final double[] lastDist = new double[]{-1, -1, -1};
	private static Player tracked = null;

	private WebAssist() {
	}

	public static void tick() {
		LocalPlayer p = Minecraft.getInstance().player;
		if (cooldown > 0) cooldown--;

		Player e = Targets.nearest(7);
		if (e != tracked) {
			tracked = e;
			lastDist[0] = lastDist[1] = lastDist[2] = -1;
		}
		if (e == null) return;
		double d = p.distanceTo(e);
		double oldest = lastDist[2];
		lastDist[2] = lastDist[1];
		lastDist[1] = lastDist[0];
		lastDist[0] = d;

		if (cooldown > 0 || PvpAssist.busy()) return;
		if (!Inv.has(Kit::cobweb)) return;

		BlockPos feet = e.blockPosition();
		if (Minecraft.getInstance().level.getBlockState(feet).is(Blocks.COBWEB)) return; // steckt schon drin

		Vec3 away = e.position().subtract(p.position()).normalize();
		boolean fleeing = oldest > 0 && d - oldest > 0.45 && Targets.motion(e).dot(away) > 0.08;
		boolean eating = e.isUsingItem() && e.getUseItem().has(DataComponents.FOOD);
		Vec3 myMove = new Vec3(p.getX() - p.xo, 0, p.getZ() - p.zo);
		boolean retreating = p.getHealth() + p.getAbsorptionAmount() <= 10 && myMove.dot(away.scale(-1)) > 0.1;

		if (!(fleeing || eating || retreating)) return;
		if (Place.at(feet, Kit::cobweb, false)) cooldown = 60;
	}
}
