package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.phys.Vec3;

/**
 * Hotkey 1: Elytra-Mace.
 *  Elytra an -> abheben -> mit Raketen hoch -> Richtung Gegner gleiten -> steiler Sturzflug
 *  -> kurz vor dem Einschlag Brustpanzer an -> Density-Mace (Schild vorher mit Axt brechen, falls er blockt).
 * Nochmal Hotkey = abbrechen. Ohne Raketen wird ein Wind Charge zum Hochschiessen benutzt (dann niedriger).
 */
public final class ElytraMace {
	private static final String OWNER = "elytra";
	private static final double CLIMB_HEIGHT = 18;
	private static final double MIN_HEIGHT = 10;

	private enum S {OFF, EQUIP, TAKEOFF, LIFTOFF, CLIMB, APPROACH, DIVE, FALL}

	private static S s = S.OFF;
	private static LivingEntity target;
	private static int t, total, rocketCd, prevSlot;
	private static boolean windMode, steering;

	private ElytraMace() {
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
		LocalPlayer p = mc().player;
		if (PvpAssist.busy()) {
			PvpAssist.msg("Gerade laeuft schon etwas anderes.");
			return;
		}
		target = Targets.pickAny(80);
		if (target == null) {
			PvpAssist.msg("Elytra-Mace: kein Ziel in Sicht (80 Bloecke).");
			return;
		}
		if (!Kit.elytra(p.getItemBySlot(EquipmentSlot.CHEST)) && !Inv.has(Kit::elytra)) {
			PvpAssist.msg("Elytra-Mace: keine Elytra dabei.");
			return;
		}
		if (!Inv.has(Kit::mace)) {
			PvpAssist.msg("Elytra-Mace: kein Mace dabei.");
			return;
		}
		boolean rockets = Inv.has(Kit::rocket);
		if (!rockets && !Inv.has(Kit::windCharge)) {
			PvpAssist.msg("Elytra-Mace: keine Raketen und keine Wind Charges.");
			return;
		}
		if (!PvpAssist.claim(OWNER)) return;
		windMode = !rockets;
		prevSlot = Inv.selected();
		total = 0;
		rocketCd = 0;
		go(S.EQUIP);
		Intervene.begin();
		PvpAssist.msg("Elytra-Mace auf §e" + target.getName().getString() + (windMode ? " §7(ohne Raketen, nur Wind Charge)" : ""));
	}

	public static void stop(String reason) {
		if (s == S.OFF) return;
		Minecraft mc = mc();
		if (steering) mc.options.keyUp.setDown(false);
		steering = false;
		SwordSwap.bypass = false;
		s = S.OFF;
		target = null;
		if (mc.player != null) {
			int sword = Inv.findHotbar(Kit::sword);
			Inv.select(sword >= 0 ? sword : prevSlot);
		}
		Rot.clear();
		PvpAssist.release(OWNER);
		if (reason != null) PvpAssist.msg("Elytra-Mace " + reason);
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
		if (rocketCd > 0) rocketCd--;
		if (total > 600) {
			stop("Zeitlimit.");
			return;
		}
		if (!Targets.validAny(target) || p.distanceTo(target) > 140) {
			stop("- Ziel weg.");
			return;
		}

		String why = Intervene.check(steering);
		if (why != null) {
			stop("abgebrochen (du hast eingegriffen: " + why + ").");
			return;
		}

		switch (s) {
			case EQUIP -> equip(p);
			case TAKEOFF -> takeoff(p);
			case LIFTOFF -> liftoff(p);
			case CLIMB -> climb(p);
			case APPROACH -> approach(p);
			case DIVE -> dive(p);
			case FALL -> fall(p);
			default -> {
			}
		}
	}

	private static void equip(LocalPlayer p) {
		if (Kit.elytra(p.getItemBySlot(EquipmentSlot.CHEST))) {
			go(S.TAKEOFF);
			return;
		}
		if (t == 1) {
			int slot = Inv.obtain(Kit::elytra);
			if (slot < 0) {
				stop("- Elytra nicht greifbar (Inventar offen?).");
				return;
			}
			Inv.select(slot);
			mc().gameMode.useItem(p, InteractionHand.MAIN_HAND); // tauscht mit dem Brustpanzer
		}
		if (t > 8) stop("- Elytra liess sich nicht anziehen.");
	}

	private static void takeoff(LocalPlayer p) {
		if (!p.onGround()) {
			go(S.LIFTOFF);
			return;
		}
		if (windMode) {
			int slot = Inv.obtain(Kit::windCharge);
			if (slot < 0) {
				stop("- kein Wind Charge greifbar.");
				return;
			}
			Inv.select(slot);
			Rot.snap(p.getYRot(), 90f);
			p.jumpFromGround();
			mc().gameMode.useItem(p, InteractionHand.MAIN_HAND);
		} else {
			p.jumpFromGround();
		}
		go(S.LIFTOFF);
	}

	private static void liftoff(LocalPlayer p) {
		if (p.isFallFlying()) {
			go(windMode ? S.APPROACH : S.CLIMB);
			return;
		}
		boolean ready = windMode ? p.getDeltaMovement().y < 0.25 : t >= 2;
		if (!p.onGround() && ready && t % 2 == 0)
			mc().getConnection().send(new ServerboundPlayerCommandPacket(p, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
		if (t > (windMode ? 50 : 25)) stop("- Abflug hat nicht geklappt.");
	}

	private static void climb(LocalPlayer p) {
		if (!p.isFallFlying()) {
			lostFlight(p);
			return;
		}
		Vec3 eye = p.getEyePosition();
		Rot.aim(Rot.yawTo(eye, target.position()), -55f, 300f);
		if (rocketCd <= 0 && rocket(p)) rocketCd = 25;
		if (p.getY() >= target.getY() + CLIMB_HEIGHT || t > 160) go(S.APPROACH);
	}

	private static void approach(LocalPlayer p) {
		if (!p.isFallFlying()) {
			lostFlight(p);
			return;
		}
		Vec3 pos = p.position(), tp = target.position();
		double h = Math.sqrt((tp.x - pos.x) * (tp.x - pos.x) + (tp.z - pos.z) * (tp.z - pos.z));
		double dy = p.getY() - target.getY();
		double speed = p.getDeltaMovement().length();
		float yaw = Rot.yawTo(p.getEyePosition(), tp);

		if (!windMode && dy < MIN_HEIGHT && h > dy) {
			Rot.aim(yaw, -25f, 300f);
			if (rocketCd <= 0 && rocket(p)) rocketCd = 20;
		} else {
			Rot.aim(yaw, 5f, 300f);
			if (!windMode && h > 25 && speed < 1.0 && rocketCd <= 0 && rocket(p)) rocketCd = 20;
		}

		if ((dy > 3 && h < dy) || (dy <= 3 && h < 6)) go(S.DIVE);
		if (t > 400) stop("- Gegner nicht erreicht.");
	}

	private static void dive(LocalPlayer p) {
		Rot.aimAt(target.getBoundingBox().getCenter(), 540f);
		double d = Targets.hitboxDist(target);
		double speed = p.getDeltaMovement().length();
		if (d < Math.max(6.0, speed * 3.0 + 2.5) || !p.isFallFlying() || p.onGround()) {
			takeOffElytra(p);
			go(S.FALL);
			return;
		}
		if (t > 140) stop("- Sturzflug zu lang.");
	}

	private static void fall(LocalPlayer p) {
		Vec3 c = target.getBoundingBox().getCenter();
		Rot.aimAt(c, 600f);

		// Mace schon mal in die Hand, damit der Treffer sofort sitzt
		if (t == 1) {
			int m = Inv.obtain(Kit::densityMace);
			if (m < 0) m = Inv.obtain(Kit::mace);
			if (m >= 0) Inv.select(m);
		}
		if (t == 5 && p.isFallFlying()) takeOffElytra(p); // falls der erste Wechsel nicht durchkam

		// Leicht Richtung Gegner steuern
		Vec3 pos = p.position();
		double h = Math.sqrt((c.x - pos.x) * (c.x - pos.x) + (c.z - pos.z) * (c.z - pos.z));
		boolean steer = h > 0.8 && !p.onGround();
		if (steer != steering) {
			mc().options.keyUp.setDown(steer);
			steering = steer;
		}

		double reach = p.entityInteractionRange() - 0.05;
		if (!p.isFallFlying() && p.fallDistance > 1.5 && Targets.hitboxDist(target) <= reach) {
			MaceHit.combo(p, target);
			stop("§aTreffer!");
			return;
		}

		// Verfehlt? Dann Landung mit Wasser abfangen
		if (p.fallDistance > 4 && !p.isFallFlying()) Extinguish.clutch();
		if (p.onGround() || p.isInWater()) {
			stop("- verfehlt.");
			return;
		}
		if (t > 120) stop("- Zeitlimit im Fall.");
	}

	/** Brustpanzer an (Elytra wandert in die Hotbar). Ohne Brustpanzer: Elytra ins Inventar. */
	private static void takeOffElytra(LocalPlayer p) {
		if (!Kit.elytra(p.getItemBySlot(EquipmentSlot.CHEST))) return;
		int slot = Inv.obtain(Kit::chestplate);
		if (slot >= 0) {
			Inv.select(slot);
			mc().gameMode.useItem(p, InteractionHand.MAIN_HAND);
		} else if (Inv.canClick()) {
			Inv.click(6, 0, ContainerInput.QUICK_MOVE); // Slot 6 = Brust-Ruestungsplatz
		}
	}

	private static boolean rocket(LocalPlayer p) {
		int slot = Inv.obtain(Kit::rocket);
		if (slot < 0) return false;
		Inv.select(slot);
		mc().gameMode.useItem(p, InteractionHand.MAIN_HAND);
		p.swing(InteractionHand.MAIN_HAND);
		return true;
	}

	private static void lostFlight(LocalPlayer p) {
		if (p.onGround() || p.isInWater()) {
			stop("- Flug unterbrochen (gelandet).");
			return;
		}
		// Kurz in der Luft rausgefallen: neu starten
		if (t % 2 == 0)
			mc().getConnection().send(new ServerboundPlayerCommandPacket(p, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
		if (t > 20) stop("- Flug ging verloren.");
	}
}
