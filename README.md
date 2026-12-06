# PvP-Assist – Meteor-Addon 1.0.0

Addon für **[Meteor Client](https://meteorclient.com)** auf **Minecraft 26.2 (Java Edition)**.

Alle Funktionen von [PvP-Assist](https://github.com/Joni231/pvpassist) – aber jede als **eigenes Meteor-Modul** in der Kategorie **„PvP-Assist“**. Du schaltest sie wie jedes andere Meteor-Modul an und aus und kannst jedem Modul eine eigene Taste geben.

## Module

| Modul | Was es macht |
|---|---|
| `sword-swap` | Beim Schlag kurz auf Axt (blockt der Gegner), Density-Mace (du fällst) oder Breach-Mace wechseln, danach zurück aufs Schwert. |
| `lunge-swap` | Nach dem ersten Speer-Stoß löst jeder Linksklick einen weiteren Stoß aus. |
| `totem-assist` | Legt mit kurzer, menschlicher Verzögerung ein Totem in die leere Nebenhand. |
| `smart-gapple` | Goldapfel im Notfall und im Kampf, normales Essen, wenn nichts los ist. |
| `self-extinguish` | Setzt Wasser unter dich, wenn du brennst, und nimmt es wieder auf. |
| `web-assist` | Spinnennetz, wenn der Gegner flieht, isst oder du dich zurückziehst. |
| `target-hud` | Name, Leben und Rüstung des Gegners neben dem Fadenkreuz. |
| `hotbar-fill` | Holt Kampf-Items aus dem Inventar in freie Hotbar-Plätze. |
| `elytra-mace` | **Ablauf:** Einschalten startet Elytra → hochfliegen → Sturzflug → Mace-Treffer. Schaltet sich danach selbst aus. |
| `tnt-cart` | **Ablauf:** Bogen, Schiene und TNT-Lore im selben Tick. Schaltet sich danach selbst aus. |
| `sky-mace` | **Ablauf:** Perle + Wind Charge, dann Mace von oben. Schaltet sich danach selbst aus. |

Tipp: Gib den drei Ablauf-Modulen (`elytra-mace`, `tnt-cart`, `sky-mace`) in Meteor eine Taste. Nochmal drücken bricht den Ablauf ab.

## ⬇️ Download

**[Neueste Version herunterladen](https://github.com/Joni231/pvpassist-meteor/releases/latest)** – dort unter „Assets“ die `.jar`-Datei anklicken.

## Installieren

1. [Fabric Loader](https://fabricmc.net/use/installer/) für Minecraft 26.2 installieren.
2. **Meteor Client für 26.2** in den Ordner `%appdata%\.minecraft\mods` legen.
3. Die `pvpassist-meteor-….jar` in denselben Ordner legen.
4. Im Minecraft-Launcher das Fabric-Profil starten und im Meteor-Menü die Kategorie **PvP-Assist** öffnen.

Benötigt Java 25. **Nicht zusammen** mit der normalen PvP-Assist-Mod benutzen, sonst würde alles doppelt passieren (Minecraft startet dann mit einem Hinweis).

## Selbst bauen

```
gradlew.bat build
```

Die fertige Mod liegt danach in `build/libs/`. Bei jeder Änderung auf GitHub wird sie außerdem automatisch gebaut und unter „Releases“ veröffentlicht.

> Hinweis: Viele Server verbieten Client-Hilfen. Nutzung auf eigene Verantwortung.
