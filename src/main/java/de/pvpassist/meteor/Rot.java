package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Blickrichtung: berechnen und WEICH drehen.
 * Die Ablaeufe setzen pro Tick nur ein Ziel (aim). Gedreht wird bei jedem Bild (frame),
 * dadurch ruckelt nichts mehr - auch bei 120+ FPS.
 * Bewegst du waehrenddessen selbst die Maus, merkt sich das 'userMoved' -> der Ablauf bricht ab.
 */
public final class Rot {
	private static boolean active = false;
	private static float goalYaw, goalPitch, speed; // speed in Grad pro Sekunde
	private static float lastYaw, lastPitch;
	private static long lastNanos = 0, lastFrameNanos = 0;
	public static boolean userMoved = false;

	private Rot() {
	}

	private static LocalPlayer p() {
		return Minecraft.getInstance().player;
	}

	public static float yawTo(Vec3 from, Vec3 to) {
		return (float) (Math.toDegrees(Math.atan2(to.z - from.z, to.x - from.x)) - 90.0);
	}

	public static float pitchTo(Vec3 from, Vec3 to) {
		double dx = to.x - from.x, dz = to.z - from.z;
		return (float) -Math.toDegrees(Math.atan2(to.y - from.y, Math.sqrt(dx * dx + dz * dz)));
	}

	/** Winkel zwischen Blickrichtung und einem Punkt (in Grad). */
	public static double angleTo(Vec3 point) {
		Vec3 eye = p().getEyePosition();
		float dy = Mth.wrapDegrees(yawTo(eye, point) - p().getYRot());
		float dp = pitchTo(eye, point) - p().getXRot();
		return Math.sqrt(dy * dy + dp * dp);
	}

	/** Neues Ziel fuer die Kamera. true = Kamera ist schon (fast) dort. */
	public static boolean aim(float yaw, float pitch, float degPerSec) {
		LocalPlayer p = p();
		if (!active) {
			active = true;
			lastYaw = p.getYRot();
			lastPitch = p.getXRot();
			userMoved = false;
			lastNanos = 0;
		}
		goalYaw = yaw;
		goalPitch = Mth.clamp(pitch, -90f, 90f);
		speed = degPerSec;
		// Falls gerade keine Bilder gezeichnet werden (z. B. F1): wenigstens pro Tick drehen
		if (System.nanoTime() - lastFrameNanos > 150_000_000L) step(degPerSec * 0.05f);
		return reached(0.6f);
	}

	public static boolean aimAt(Vec3 point, float degPerSec) {
		Vec3 eye = p().getEyePosition();
		return aim(yawTo(eye, point), pitchTo(eye, point), degPerSec);
	}

	public static boolean reached(float tolerance) {
		LocalPlayer p = p();
		return Math.abs(Mth.wrapDegrees(goalYaw - p.getYRot())) < tolerance && Math.abs(goalPitch - p.getXRot()) < tolerance;
	}

	/** Sofort hinschauen (ohne dass es als Maus-Eingriff zaehlt). */
	public static void snap(float yaw, float pitch) {
		LocalPlayer p = p();
		float dy = Mth.wrapDegrees(yaw - p.getYRot());
		float dp = Mth.clamp(pitch, -90f, 90f) - p.getXRot();
		apply(p, dy, dp);
	}

	/** Ablauf vorbei: Kamera gehoert wieder dir. */
	public static void clear() {
		active = false;
		userMoved = false;
	}

	/** Wird bei jedem gezeichneten Bild aufgerufen. */
	public static void frame() {
		LocalPlayer p = p();
		long now = System.nanoTime();
		lastFrameNanos = now;
		if (p == null || !active) {
			lastNanos = 0;
			return;
		}
		float dt = lastNanos == 0 ? 0.016f : Math.min(0.1f, (now - lastNanos) / 1e9f);
		lastNanos = now;

		// Hast du selbst die Maus bewegt?
		if (Math.abs(Mth.wrapDegrees(p.getYRot() - lastYaw)) > 2.5f || Math.abs(p.getXRot() - lastPitch) > 2.5f)
			userMoved = true;

		step(speed * dt);
	}

	private static void step(float max) {
		LocalPlayer p = p();
		float dy = Mth.wrapDegrees(goalYaw - p.getYRot());
		float dp = goalPitch - p.getXRot();
		apply(p, Mth.clamp(dy, -max, max), Mth.clamp(dp, -max, max));
	}

	private static void apply(LocalPlayer p, float dy, float dp) {
		float newPitch = Mth.clamp(p.getXRot() + dp, -90f, 90f);
		dp = newPitch - p.getXRot();
		p.setYRot(p.getYRot() + dy);
		p.setXRot(newPitch);
		// wie bei echter Mausbewegung auch den "vorherigen" Wert mitziehen -> kein Zittern beim Zeichnen
		p.yRotO += dy;
		p.xRotO += dp;
		lastYaw = p.getYRot();
		lastPitch = p.getXRot();
	}

	/** Meldet dem Server die echte Blickrichtung (nach einem kurzen Blick nach unten). */
	public static void resync() {
		LocalPlayer p = p();
		Minecraft.getInstance().getConnection().send(new ServerboundMovePlayerPacket.Rot(p.getYRot(), p.getXRot(), p.onGround(), p.horizontalCollision));
	}
}
