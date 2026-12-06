package de.pvpassist.meteor.modules;

import de.pvpassist.meteor.Features;
import de.pvpassist.meteor.PvpAssist;

/** Modul, das beim Einschalten einen Ablauf startet und sich danach selbst ausschaltet. */
public abstract class PaActionModule extends PaModule {
	protected PaActionModule(Features.F feature) {
		super(feature);
	}

	@Override
	public void onActivate() {
		PvpAssist.startAction(feature);
	}
}
