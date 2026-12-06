package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Hotkey 2: TNT-Cart mit Flame-Bow - da, wo du hinschaust, mit sofortiger Explosion.
 *  1. Du schaust auf den Boden (in Platzier-Reichweite) und drueckst den Hotkey.
 *  2. Bogen ca. 0,5 s spannen und dabei genau auf die Stelle zielen.
 *  3. Im selben Tick: Pfeil los -> Schiene setzen -> TNT-Lore setzen.
 *  4. Der Pfeil ist noch in der Luft und trifft die Lore 1-3 Ticks spaeter -> Explosion.
 * Reihenfolge muss so sein: ein Slot-Wechsel vor dem Loslassen wuerde das Spannen abbrechen.
 * Eingreifen (Maus, Tasten, Hotbar) oder nochmal Hotkey = abbrechen, ohne Schuss.
 */
public final class TntCart {
	private static final String OWNER = "tnt";
	private static final int DRAW_TICKS = 10;

	private enum S {OFF, DRAW}

	private static S s = S.OFF;
	private static BlockPos spot;
	private static int t, prevSlot, settled;

	private TntCart() {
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
		if (!Inv.has(Kit::flameBow)) {
			PvpAssist.msg("TNT-Cart: kein Bogen mit Flamme.");
			return;
		}
		if (!Inv.has(Kit::arrow)) {
			PvpAssist.msg("TNT-Cart: keine Pfeile.");
			return;
		}
		if (!Inv.has(Kit::rail)) {
			PvpAssist.msg("TNT-Cart: keine Schienen.");
			return;
		}
		if (!Inv.has(Kit::tntCart)) {
			PvpAssist.msg("TNT-Cart: keine TNT-Loren.");
			return;
		}
		String problem = spotFromCrosshair();
		if (problem != null) {
			PvpAssist.msg("TNT-Cart: " + problem);
			return;
		}
		if (!PvpAssist.claim(OWNER)) return;
		prevSlot = Inv.selected();
		int bow = Inv.obtain(Kit::flameBow);
		if (bow < 0) {
			PvpAssist.release(OWNER);
			PvpAssist.msg("TNT-Cart: Bogen nicht greifbar (Inventar offen?).");
			return;
		}
		Inv.select(bow);
		mc().gameMode.useItem(p, InteractionHand.MAIN_HAND);
		mc().options.keyUse.setDown(true);
		Intervene.begin();
		settled = 0;
		s = S.DRAW;
		t = 0;
	}

	public static void stop(String reason) {
		if (s == S.OFF) return;
		Minecraft mc = mc();
		s = S.OFF;
		if (mc.player != null) {
			// Erst Platz wechseln (bricht das Spannen ohne Schuss ab), dann Taste loslassen
			int sword = Inv.findHotbar(Kit::sword);
			Inv.select(sword >= 0 ? sword : prevSlot);
			if (mc.player.isUsingItem() && Kit.flameBow(mc.player.getUseItem())) mc.player.stopUsingItem();
		}
		mc.options.keyUse.setDown(false);
		Rot.clear();
		PvpAssist.release(OWNER);
		if (reason != null) PvpAssist.msg("TNT-Cart " + reason);
	}

	public static void tick() {
		if (s != S.DRAW) return;
		LocalPlayer p = mc().player;
		t++;

		String why = Intervene.check(false);
		if (why != null) {
			stop("abgebrochen (du hast eingegriffen: " + why + ").");
			return;
		}
		if (t > 2 && !(p.isUsingItem() && Kit.flameBow(p.getMainHandItem()))) {
			stop("- Bogen wurde nicht gespannt (keine Pfeile?).");
			return;
		}
		mc().options.keyUse.setDown(true);

		// Pfeil-Tempo beim Loslassen (der Server zaehlt die Spann-Ticks ab Start mit)
		double speed = Ballistics.bowPower(Math.max(t, DRAW_TICKS)) * 3.0;
		Vec3 start = p.getEyePosition().subtract(0, 0.1, 0);
		Vec3 vel = p.getKnownMovement();
		vel = new Vec3(vel.x, p.onGround() ? 0 : vel.y, vel.z);
		Vec3 aimPoint = new Vec3(spot.getX() + 0.5, spot.getY() + 0.35, spot.getZ() + 0.5);
		Ballistics.Shot shot = Ballistics.solveDirect(start, aimPoint, vel, speed);
		if (shot == null) {
			stop("- kein passender Schusswinkel.");
			return;
		}
		boolean reached = Rot.aim(shot.yaw(), shot.pitch(), 720f);
		settled = reached ? settled + 1 : 0;

		// Blickrichtung muss schon einen Tick lang beim Server sein
		if (t >= DRAW_TICKS && settled >= 2) {
			fire(p);
			return;
		}
		if (t > 60) stop("- Zielen dauerte zu lang.");
	}

	/** Alles in EINEM Tick: Pfeil los, Schiene, Lore. */
	private static void fire(LocalPlayer p) {
		Minecraft mc = mc();
		mc.options.keyUse.setDown(false);
		mc.gameMode.releaseUsingItem(p);

		if (!Place.at(spot, Kit::rail, true)) {
			stop("- Schiene liess sich nicht setzen.");
			return;
		}
		BlockHitResult bhr = new BlockHitResult(new Vec3(spot.getX() + 0.5, spot.getY() + 0.1, spot.getZ() + 0.5), Direction.UP, spot, false);
		if (!Place.useOn(bhr, Kit::tntCart)) {
			stop("- TNT-Lore nicht greifbar.");
			return;
		}
		stop("§aBumm!");
	}

	/** Nimmt den Block im Fadenkreuz als Boden. Gibt einen Grund zurueck, falls es nicht geht. */
	private static String spotFromCrosshair() {
		Minecraft mc = mc();
		if (!(mc.hitResult instanceof BlockHitResult bhr) || bhr.getType() == HitResult.Type.MISS)
			return "schau auf den Boden (in Reichweite).";
		BlockPos ground = bhr.getBlockPos();
		BlockPos c = ground.above();
		if (!Place.solid(ground)) return "da kann keine Schiene drauf.";
		if (mc.level.getBlockState(c).getBlock() instanceof BaseRailBlock) return "da liegt schon eine Schiene.";
		if (!Place.free(c)) return "ueber dem Block ist kein Platz.";
		Vec3 face = Vec3.atCenterOf(ground).add(0, 0.5, 0);
		if (mc.player.getEyePosition().distanceTo(face) > Place.reach()) return "zu weit weg zum Hinsetzen.";
		if (mc.player.position().distanceTo(Vec3.atBottomCenterOf(c)) < 2.0) return "zu nah an dir (mind. 2 Bloecke).";
		spot = c;
		return null;
	}
}
