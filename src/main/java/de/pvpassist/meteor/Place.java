package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

/** Bloecke/Items setzen - nur in normaler Reichweite, wie ein echter Rechtsklick. */
public final class Place {
	private Place() {
	}

	private static Minecraft mc() {
		return Minecraft.getInstance();
	}

	public static boolean solid(BlockPos pos) {
		BlockState s = mc().level.getBlockState(pos);
		return !s.getCollisionShape(mc().level, pos).isEmpty();
	}

	public static boolean free(BlockPos pos) {
		return mc().level.getBlockState(pos).canBeReplaced();
	}

	public static double reach() {
		return mc().player.blockInteractionRange() - 0.1;
	}

	/** Findet eine feste Nachbarflaeche, an die man 'pos' anklicken kann. Bevorzugt den Boden. */
	public static BlockHitResult supportFor(BlockPos pos, boolean floorOnly) {
		Vec3 eye = mc().player.getEyePosition();
		Direction[] order = floorOnly
			? new Direction[]{Direction.DOWN}
			: new Direction[]{Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP};
		for (Direction d : order) {
			BlockPos n = pos.relative(d);
			if (!solid(n)) continue;
			Direction face = d.getOpposite();
			Vec3 hit = Vec3.atCenterOf(n).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
			if (eye.distanceTo(hit) > reach()) continue;
			return new BlockHitResult(hit, face, n, false);
		}
		return null;
	}

	/** Setzt ein Item an 'pos' und waehlt danach wieder den alten Hotbar-Platz. */
	public static boolean at(BlockPos pos, Predicate<ItemStack> item, boolean floorOnly) {
		if (!free(pos)) return false;
		BlockHitResult bhr = supportFor(pos, floorOnly);
		if (bhr == null) return false;
		return useOn(bhr, item);
	}

	public static boolean useOn(BlockHitResult bhr, Predicate<ItemStack> item) {
		LocalPlayer p = mc().player;
		int slot = Inv.obtain(item);
		if (slot < 0) return false;
		int prev = Inv.selected();
		Inv.select(slot);
		mc().gameMode.useItemOn(p, InteractionHand.MAIN_HAND, bhr);
		p.swing(InteractionHand.MAIN_HAND);
		Inv.select(prev);
		return true;
	}

	/** Benutzt ein Item mit Blick senkrecht nach unten (Wassereimer), ohne dass die Kamera sichtbar springt. */
	public static boolean useLookingDown(Predicate<ItemStack> item) {
		LocalPlayer p = mc().player;
		int slot = Inv.obtain(item);
		if (slot < 0) return false;
		int prev = Inv.selected();
		float pitch = p.getXRot();
		Inv.select(slot);
		p.setXRot(90f);
		mc().gameMode.useItem(p, InteractionHand.MAIN_HAND);
		p.setXRot(pitch);
		Inv.select(prev);
		Rot.resync();
		return true;
	}

	/** Erster fester Block unter den Fuessen (max. 'depth' Bloecke), sonst null. */
	public static BlockPos groundBelow(int depth) {
		BlockPos pos = mc().player.blockPosition();
		for (int i = 0; i <= depth; i++) {
			BlockPos b = pos.below(i);
			if (solid(b)) return b;
		}
		return null;
	}
}
