package de.pvpassist.meteor.modules;

import de.pvpassist.meteor.Features;
import de.pvpassist.meteor.PvpAssist;
import de.pvpassist.meteor.PvpAssistAddon;
import meteordevelopment.meteorclient.systems.modules.Module;

/** Basis fuer alle PvP-Assist-Module: ein Modul = eine Funktion. */
public abstract class PaModule extends Module {
	public final Features.F feature;

	protected PaModule(Features.F feature) {
		super(PvpAssistAddon.CATEGORY, feature.name, feature.info);
		this.feature = feature;
		Features.register(this);
	}

	@Override
	public void onDeactivate() {
		PvpAssist.onFeatureChanged(feature);
	}
}
