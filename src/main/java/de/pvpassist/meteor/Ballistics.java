package de.pvpassist.meteor;

import net.minecraft.world.phys.Vec3;

/**
 * Flugbahn eines voll gespannten Bogenpfeils (Vanilla-Physik):
 * pro Tick: Position += Tempo; Tempo *= 0,99; Tempo.y -= 0,05. Starttempo = 3 Bloecke/Tick.
 */
public final class Ballistics {
	public static final double ARROW_SPEED = 3.0;

	private Ballistics() {
	}

	/** Ergebnis: Blickrichtung und Flugzeit in Ticks. */
	public record Shot(float yaw, float pitch, int ticks) {
	}

	/**
	 * Hoher Bogenschuss (Pfeil kommt fast senkrecht von oben).
	 * start = Abschusspunkt (Auge - 0,1), shooterVel = eigene Bewegung (wird vom Spiel auf den Pfeil addiert).
	 */
	public static Shot solveHigh(Vec3 start, Vec3 target, Vec3 shooterVel) {
		return solve(start, target, shooterVel, ARROW_SPEED, -89.5f, -30f, 0.25f);
	}

	/** Flacher, direkter Schuss (fuer kurze Entfernung). arrowSpeed = Spannkraft * 3. */
	public static Shot solveDirect(Vec3 start, Vec3 target, Vec3 shooterVel, double arrowSpeed) {
		return solve(start, target, shooterVel, arrowSpeed, 89.5f, -45f, -0.1f);
	}

	/** Spannkraft wie im Spiel (BowItem): 0..1 nach gespannten Ticks. */
	public static double bowPower(int ticks) {
		double f = ticks / 20.0;
		f = (f * f + f * 2.0) / 3.0;
		return Math.min(1.0, f);
	}

	private static Shot solve(Vec3 start, Vec3 target, Vec3 shooterVel, double arrowSpeed, float from, float to, float stepSize) {
		float yaw = Rot.yawTo(start, target);
		double horiz = Math.sqrt((target.x - start.x) * (target.x - start.x) + (target.z - start.z) * (target.z - start.z));
		double dy = target.y - start.y;

		double prevErr = Double.NaN;
		float prevPitch = 0;
		int steps = (int) Math.abs((to - from) / stepSize);
		for (int i = 0; i <= steps; i++) {
			float pitch = from + i * stepSize;
			double[] r = simulate(yaw, pitch, dy, shooterVel, arrowSpeed);
			if (r == null) {
				prevErr = Double.NaN;
				continue;
			}
			double err = r[0] - horiz;
			if (err >= 0) {
				float best = pitch;
				if (!Double.isNaN(prevErr) && prevErr < 0) {
					double f = -prevErr / (err - prevErr);
					best = (float) (prevPitch + (pitch - prevPitch) * f);
				}
				double[] fin = simulate(yaw, best, dy, shooterVel, arrowSpeed);
				int ticks = fin != null ? (int) Math.round(fin[1]) : (int) Math.round(r[1]);
				return new Shot(yaw, best, ticks);
			}
			prevErr = err;
			prevPitch = pitch;
		}
		return null;
	}

	/** {horizontale Strecke entlang der Blickrichtung beim Erreichen der Zielhoehe (im Fallen), Ticks} */
	private static double[] simulate(float yaw, float pitch, double dy, Vec3 shooterVel, double speed) {
		Vec3 dir = Vec3.directionFromRotation(pitch, yaw);
		double ux = dir.x, uz = dir.z;
		double hl = Math.sqrt(ux * ux + uz * uz);
		if (hl < 1e-6) return null;
		ux /= hl;
		uz /= hl;

		double vx = dir.x * speed + shooterVel.x;
		double vy = dir.y * speed + shooterVel.y;
		double vz = dir.z * speed + shooterVel.z;
		double x = 0, y = 0, z = 0;
		for (int tick = 1; tick <= 300; tick++) {
			double px = x, py = y, pz = z;
			x += vx;
			y += vy;
			z += vz;
			vx *= 0.99;
			vy *= 0.99;
			vz *= 0.99;
			vy -= 0.05;
			if (y <= dy && py > dy && (y - py) < 0) {
				double f = (py - dy) / (py - y);
				double hx = px + (x - px) * f, hz = pz + (z - pz) * f;
				return new double[]{hx * ux + hz * uz, tick - 1 + f};
			}
			if (y < dy - 60) return null;
		}
		return null;
	}
}
