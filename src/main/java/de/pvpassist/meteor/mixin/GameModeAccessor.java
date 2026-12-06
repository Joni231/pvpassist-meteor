package de.pvpassist.meteor.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultiPlayerGameMode.class)
public interface GameModeAccessor {
	/** Schickt den aktuell gewaehlten Hotbar-Slot sofort an den Server. */
	@Invoker("ensureHasSentCarriedItem")
	void pvpassistm$sync();
}
