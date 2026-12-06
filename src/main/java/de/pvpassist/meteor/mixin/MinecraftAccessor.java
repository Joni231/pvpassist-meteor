package de.pvpassist.meteor.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
	@Accessor("missTime")
	void pvpassistm$setMissTime(int value);

	/** Echter Linksklick (fuer den Lunge-Stoss im Sky-Mace). */
	@Invoker("startAttack")
	boolean pvpassistm$startAttack();
}
