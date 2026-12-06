package de.pvpassist.meteor;

import de.pvpassist.meteor.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.Vec3;

/**
 * Hotkey 3: Sky-Mace (ohne Elytra).
 *  1. Enderperle senkrecht nach oben werfen.
 *  2. Wind Charge hinterher - er holt die langsamer werdende Perle ein und loest sie in der Luft aus.
 *     Der Zeitpunkt wird so berechnet, dass das ca. 16 Bloecke ueber dir passiert.
 *  3. Du wirst hochteleportiert und faellst Richtung Ziel.
 *  4. Unterwegs: Lunge-Stoesse (falls Lunge-Speer dabei), um seitlich ranzukommen.
 *  5. Einschlag: Axt (falls er blockt) + Density-Mace.
 * Eingreifen oder nochmal Hotkey = abbrechen. Braucht freien Himmel ueber dir.
 */
public final class SkyMace {
	private static final String OWNER = "skymace";
	private static final double HEIGHT = 16;
	private static final double WIND_SPEED = 1.5;

	private enum S {OFF, PEARL, WIND, TP, FALL}

	private static S s = S.OFF;
	private static LivingEntity target;
	private static ThrownEnderpearl pearl;
	private static int t, total, prevSlot, carrier, lungeCd;
	private static double startY;
	private static boolean steering;

	private SkyMace() {
	}

	private static Minecraft mc() {
		return Minecraft.getInstance();
	}

	/** true, solange der Ablauf laeuft. */
	public static boolean running() {
		return s != S.OFF;
	}

	public static void toggle() {
		if (s != S.OFF) stop("abgebrochen.");
		else start();
	}

	private static void start() {
		Minecraft mc = mc();
		LocalPlayer p = mc.player;
		if (PvpAssist.busy()) {
			PvpAssist.msg("Gerade laeuft schon etwas anderes.");
			return;
		}
		target = Targets.pickAny(30);
		if (target == null) {
			PvpAssist.msg("Sky-Mace: kein Ziel in Sicht (30 Bloecke).");
			return;
		}
		if (!Inv.has(Kit::pearl)) {
			PvpAssist.msg("Sky-Mace: keine Enderperlen.");
			return;
		}
		if (!Inv.has(Kit::windCharge)) {
			PvpAssist.msg("Sky-Mace: keine Wind Charges.");
			return;
		}
		if (!Inv.has(Kit::mace)) {
			PvpAssist.msg("Sky-Mace: kein Mace dabei.");
			return;
		}
		if (!mc.level.canSeeSky(p.blockPosition().above())) {
			PvpAssist.msg("Sky-Mace: ueber dir ist kein freier Himmel.");
			return;
		}
		if (!PvpAssist.claim(OWNER)) return;
		prevSlot = Inv.selected();
		startY = p.getY();
		total = 0;
		lungeCd = 0;
		pearl = null;
		steering = false;
		Intervene.begin();
		go(S.PEARL);
		PvpAssist.msg("Sky-Mace auf §e" + target.getName().getString());
	}

	public static void stop(String reason) {
		if (s == S.OFF) return;
		Minecraft mc = mc();
		if (steering) mc.options.keyUp.setDown(false);
		steering = false;
		s = S.OFF;
		target = null;
		pearl = null;
		if (mc.player != null) {
			int sword = Inv.findHotbar(Kit::sword);
			Inv.select(sword >= 0 ? sword : prevSlot);
		}
		Rot.clear();
		PvpAssist.release(OWNER);
		if (reason != null) PvpAssist.msg("Sky-Mace " + reason);
	}

	private static void go(S next) {
		s = next;
		t = 0;
	}

	public static void tick() {
		if (s == S.OFF) return;
		LocalPlayer p = mc().player;
		total++;
		t++;
		if (lungeCd > 0) lungeCd--;

		String why = Intervene.check(steering);
		if (why != null) {
			stop("abgebrochen (du hast eingegriffen: " + why + ").");
			return;
		}
		if (!Targets.validAny(target) || p.distanceTo(target) > 60) {
			stop("- Ziel weg.");
			return;
		}
		if (total > 240) {
			stop("- Zeitlimit.");
			return;
		}

		switch (s) {
			case PEARL -> throwPearl(p);
			case WIND -> waitWind(p);
			case TP -> waitTeleport(p);
			case FALL -> fall(p);
			default -> {
			}
		}
	}

	private static void throwPearl(LocalPlayer p) {
		int slot = Inv.obtain(Kit::pearl);
		if (slot < 0) {
			stop("- Perle nicht greifbar (Inventar offen?).");
			return;
		}
		Inv.select(slot);
		Rot.snap(p.getYRot(), -90f);
		mc().gameMode.useItem(p, InteractionHand.MAIN_HAND);
		p.swing(InteractionHand.MAIN_HAND);
		// Leere Hand nehmen, damit die Angriffsleiste fuer den Lunge-Stoss schon voll ist
		carrier = Inv.emptyHotbarSlot(-1);
		if (carrier >= 0) Inv.select(carrier);
		go(S.WIND);
	}

	private static void waitWind(LocalPlayer p) {
		if (pearl == null || pearl.isRemoved()) pearl = findPearl(p);
		if (pearl == null) {
			if (t > 6) stop("- Perle nicht gefunden.");
			return;
		}
		double h = predictInterceptHeight(p, pearl);
		if (h >= HEIGHT || pearl.getDeltaMovement().y < 0.2 || t > 25) {
			int slot = Inv.obtain(Kit::windCharge);
			if (slot < 0) {
				stop("- Wind Charge nicht greifbar.");
				return;
			}
			Inv.select(slot);
			Rot.snap(p.getYRot(), -90f);
			mc().gameMode.useItem(p, InteractionHand.MAIN_HAND);
			p.swing(InteractionHand.MAIN_HAND);
			if (carrier >= 0) Inv.select(carrier);
			go(S.TP);
		}
	}

	private static void waitTeleport(LocalPlayer p) {
		if (p.getY() - startY > 5 || p.getY() - p.yo > 4) {
			go(S.FALL);
			return;
		}
		if (t > 40) stop("- der Wind Charge hat die Perle verfehlt.");
	}

	private static void fall(LocalPlayer p) {
		Vec3 c = target.getBoundingBox().getCenter();
		Rot.aimAt(c, 600f);

		Vec3 pos = p.position();
		double h = Math.sqrt((c.x - pos.x) * (c.x - pos.x) + (c.z - pos.z) * (c.z - pos.z));

		// Lunge-Stoss Richtung Ziel, solange es seitlich noch zu weit ist
		if (h > 2.5 && lungeCd <= 0 && t > 2 && p.getAttackStrengthScale(0f) >= 1f && Rot.reached(8f)) {
			if (lunge(p)) lungeCd = 6;
		}

		boolean steer = h > 0.8 && !p.onGround();
		if (steer != steering) {
			mc().options.keyUp.setDown(steer);
			steering = steer;
		}

		// Mace schon in die Hand, sobald kein Lunge mehr noetig ist
		if (h <= 2.5 && !Kit.mace(p.getMainHandItem())) {
			int m = Inv.obtain(Kit::densityMace);
			if (m < 0) m = Inv.obtain(Kit::mace);
			if (m >= 0) Inv.select(m);
		}

		double reach = p.entityInteractionRange() - 0.05;
		if (p.fallDistance > 1.5 && Targets.hitboxDist(target) <= reach) {
			MaceHit.combo(p, target);
			stop("§aTreffer!");
			return;
		}

		if (p.fallDistance > 4) Extinguish.clutch();
		if ((p.onGround() || p.isInWater()) && t > 2) {
			stop("- verfehlt.");
			return;
		}
		if (t > 120) stop("- Zeitlimit im Fall.");
	}

	/** Lunge-Speer kurz waehlen, echter Linksklick, zurueck - alles im selben Tick. */
	private static boolean lunge(LocalPlayer p) {
		Minecraft mc = mc();
		int spear = Inv.obtain(Kit::lungeSpear);
		if (spear < 0) return false;
		int cur = Inv.selected();
		Inv.select(spear);
		((MinecraftAccessor) mc).pvpassistm$setMissTime(0);
		((MinecraftAccessor) mc).pvpassistm$startAttack();
		Inv.select(cur);
		return true;
	}

	private static ThrownEnderpearl findPearl(LocalPlayer p) {
		ThrownEnderpearl best = null;
		double bestD = 3.0;
		for (Entity e : mc().level.entitiesForRendering()) {
			if (!(e instanceof ThrownEnderpearl tp) || tp.isRemoved()) continue;
			if (tp.getY() < p.getY()) continue;
			double dx = tp.getX() - p.getX(), dz = tp.getZ() - p.getZ();
			double d = Math.sqrt(dx * dx + dz * dz);
			if (d < bestD && tp.tickCount < 15) {
				bestD = d;
				best = tp;
			}
		}
		return best;
	}

	/**
	 * Wie hoch (ueber deinen Fuessen) wuerde der Wind Charge die Perle treffen, wenn er JETZT geworfen wird?
	 * Perle: Tempo *= 0,99 und -0,03 pro Tick. Wind Charge: gerade hoch mit 1,5 Bloecken pro Tick.
	 */
	private static double predictInterceptHeight(LocalPlayer p, ThrownEnderpearl pe) {
		double py = pe.getY(), vy = pe.getDeltaMovement().y;
		double wy = p.getEyeY() - 0.1;
		double wv = WIND_SPEED + (p.onGround() ? 0 : p.getDeltaMovement().y);
		for (int i = 0; i < 80; i++) {
			py += vy;
			vy = vy * 0.99 - 0.03;
			wy += wv;
			if (wy >= py - 0.3) return py - p.getY();
		}
		return -1;
	}
}
