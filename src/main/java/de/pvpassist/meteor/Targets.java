package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Gegner finden und Abstaende messen. */
public final class Targets {
	private Targets() {
	}

	public static boolean valid(Player e) {
		LocalPlayer p = Minecraft.getInstance().player;
		return e != null && e != p && e.isAlive() && !e.isSpectator() && !e.isRemoved();
	}

	public static Player nearest(double range) {
		Minecraft mc = Minecraft.getInstance();
		Player best = null;
		double bestD = range;
		for (Player e : mc.level.players()) {
			if (!valid(e)) continue;
			double d = mc.player.distanceTo(e);
			if (d < bestD) {
				bestD = d;
				best = e;
			}
		}
		return best;
	}

	/** Jedes Lebewesen ausser dir selbst (Spieler, Mobs, Ruestungsstaender ...). */
	public static boolean validAny(LivingEntity e) {
		LocalPlayer p = Minecraft.getInstance().player;
		return e != null && e != p && e.isAlive() && !e.isRemoved() && !e.isSpectator();
	}

	/**
	 * Ziel fuer den Elytra-Mace: das Lebewesen im Fadenkreuz, sonst das, auf das du
	 * am ehesten schaust (max. 25 Grad daneben), sonst das naechste.
	 */
	public static LivingEntity pickAny(double range) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity e && validAny(e)) return e;
		LivingEntity best = null, nearest = null;
		double bestAngle = 25, nearestD = range;
		for (Entity en : mc.level.entitiesForRendering()) {
			if (!(en instanceof LivingEntity e) || !validAny(e)) continue;
			double d = mc.player.distanceTo(e);
			if (d > range) continue;
			double a = Rot.angleTo(e.getBoundingBox().getCenter());
			if (a < bestAngle) {
				bestAngle = a;
				best = e;
			}
			if (d < nearestD) {
				nearestD = d;
				nearest = e;
			}
		}
		return best != null ? best : nearest;
	}

	/** Abstand vom Auge zum naechsten Punkt der Hitbox (so prueft auch der Server die Reichweite). */
	public static double hitboxDist(Entity e) {
		Vec3 eye = Minecraft.getInstance().player.getEyePosition();
		AABB b = e.getBoundingBox();
		double x = Math.max(b.minX, Math.min(eye.x, b.maxX));
		double y = Math.max(b.minY, Math.min(eye.y, b.maxY));
		double z = Math.max(b.minZ, Math.min(eye.z, b.maxZ));
		return eye.distanceTo(new Vec3(x, y, z));
	}

	/** Bewegung des Gegners im letzten Tick. */
	public static Vec3 motion(Player e) {
		return new Vec3(e.getX() - e.xo, e.getY() - e.yo, e.getZ() - e.zo);
	}
}
