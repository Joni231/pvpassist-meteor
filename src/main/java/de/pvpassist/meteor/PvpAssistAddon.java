package de.pvpassist.meteor;

import de.pvpassist.meteor.modules.*;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.world.item.Items;

/** PvP-Assist als Meteor-Addon: jede Funktion ist ein eigenes Modul in der Kategorie "PvP-Assist". */
public class PvpAssistAddon extends MeteorAddon {
	public static final Category CATEGORY = new Category("PvP-Assist", Items.MACE::getDefaultInstance);

	@Override
	public void onInitialize() {
		Modules m = Modules.get();
		m.add(new SwordSwapModule());
		m.add(new LungeSwapModule());
		m.add(new TotemAssistModule());
		m.add(new SmartGappleModule());
		m.add(new SelfExtinguishModule());
		m.add(new WebAssistModule());
		m.add(new TargetHudModule());
		m.add(new HotbarFillModule());
		m.add(new ElytraMaceModule());
		m.add(new TntCartModule());
		m.add(new SkyMaceModule());

		MeteorClient.EVENT_BUS.subscribe(PvpAssist.INSTANCE);
	}

	@Override
	public void onRegisterCategories() {
		Modules.registerCategory(CATEGORY);
	}

	@Override
	public String getPackage() {
		return "de.pvpassist.meteor";
	}

	@Override
	public GithubRepo getRepo() {
		return new GithubRepo("Joni231", "pvpassist-meteor");
	}
}
