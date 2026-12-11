# PvP-Assist – Meteor-Addon 1.1.0

Addon für **[Meteor Client](https://meteorclient.com)** auf **Minecraft 1.21.11, 26.1, 26.2 und 26.3 (Java Edition)**.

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

Wähle deine Minecraft-Version:

| Minecraft | Download |
|---|---|
| **26.3** | [Version 1.1.0 für 26.3](https://github.com/Joni231/pvpassist-meteor/releases/tag/v1.1.0-mc26.3) |
| **26.2** | [Version 1.1.0 für 26.2](https://github.com/Joni231/pvpassist-meteor/releases/tag/v1.1.0-mc26.2) |
| **26.1** | [Version 1.1.0 für 26.1](https://github.com/Joni231/pvpassist-meteor/releases/tag/v1.1.0-mc26.1) |
| **1.21.11** | [Version 1.1.0 für 1.21.11](https://github.com/Joni231/pvpassist-meteor/releases/tag/v1.1.0-mc1.21.11) |

Im Release findest du die Datei `pvpassist-meteor-1.1.0+mc….jar`.

Alle Versionen: [Releases](https://github.com/Joni231/pvpassist-meteor/releases)

## Updates

Ab dieser Version prüft die Mod beim Start selbst, ob es auf GitHub eine neuere Version für deine Minecraft-Version gibt. Wenn ja, fragt sie dich im Hauptmenü, ob du aktualisieren willst. Die neue Datei wird heruntergeladen und ersetzt die alte, sobald du Minecraft beendest – beim nächsten Start ist das Update aktiv.

## Installieren

1. [Fabric Loader](https://fabricmc.net/use/installer/) für deine Minecraft-Version installieren.
2. **Meteor Client für deine Minecraft-Version** in den Ordner `%appdata%\.minecraft\mods` legen.
3. Die `pvpassist-meteor-….jar` in denselben Ordner legen.
4. Im Minecraft-Launcher das Fabric-Profil starten und im Meteor-Menü die Kategorie **PvP-Assist** öffnen.

Benötigt Java 21 (für 1.21.11) bzw. Java 25 (für 26.x) – der Minecraft-Launcher bringt das automatisch mit. **Nicht zusammen** mit der normalen PvP-Assist-Mod benutzen, sonst würde alles doppelt passieren (Minecraft startet dann mit einem Hinweis).

## Selbst bauen

```
gradlew.bat build -Pmc=26.2
```

Statt `26.2` geht auch `1.21.11`, `26.1` oder `26.3`.

Die fertige Mod liegt danach in `build/libs/`. Bei jeder Änderung auf GitHub wird sie außerdem automatisch gebaut und unter „Releases“ veröffentlicht.

> Hinweis: Viele Server verbieten Client-Hilfen. Nutzung auf eigene Verantwortung.
