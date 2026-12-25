<p align="center">
  <img src="work/build/pack.png" width="144" alt="Wappen von World of Minecraft: Battle of Steve">
</p>

# World of Minecraft: Battle of Steve

Ein Fantasy-Ressourcenpaket für **Minecraft Java Edition 26.3** mit bemalten Oberflächen, Leder, Metallbeschlägen, farbigen Edelsteinen, einer eigenen Benutzeroberfläche und hochaufgelöster Serifenschrift.

## [Download für pre.10](https://github.com/Krynlis/world-of-minecraft-battle-of-steve/releases/tag/v2.0.0-pre.10)

[64×](https://github.com/Krynlis/world-of-minecraft-battle-of-steve/releases/download/v2.0.0-pre.10/World-of-Minecraft-Battle-of-Steve-26.3-64x-pre10.zip) · [128×](https://github.com/Krynlis/world-of-minecraft-battle-of-steve/releases/download/v2.0.0-pre.10/World-of-Minecraft-Battle-of-Steve-26.3-128x-pre10.zip) · [256×](https://github.com/Krynlis/world-of-minecraft-battle-of-steve/releases/download/v2.0.0-pre.10/World-of-Minecraft-Battle-of-Steve-26.3-256x-pre10.zip) · [512×](https://github.com/Krynlis/world-of-minecraft-battle-of-steve/releases/download/v2.0.0-pre.10/World-of-Minecraft-Battle-of-Steve-26.3-512x-pre10.zip) · [Gemäldegalerie](https://github.com/Krynlis/world-of-minecraft-battle-of-steve/releases/download/v2.0.0-pre.10/Battle-of-Steve-Galerie.html)

Wähle eine Auflösung und lege die ZIP ungeöffnet in den Ordner `resourcepacks`. Aktiviere sie unter **Optionen → Ressourcenpakete**. Für zusätzliche Mobmodelle und Animationen brauchst du **Entity Model Features (EMF)** und **Entity Texture Features (ETF)**.

### Paketname und Generator

Der Generator und die vier ZIPs verwenden ab pre.10 dasselbe Schema. Die erste Zeile ist der Dateiname im Format `Name-MCVersion-Auflösung-TexturepackVersion.zip`. Minecraft kann ihn in der Liste mit „…“ abkürzen. Die zwei Beschreibungszeilen in `pack.mcmeta` bleiben davon unabhängig.

```text
World of Minecraft - Battle of Steve-26.3-512x-pre10.zip
26.3 - World of Minecraft:
Battle of Steve - By Krynlis
```

In Dateinamen ersetzt ein Bindestrich den Doppelpunkt. Die ZIPs auf GitHub verwenden auch für Leerzeichen Bindestriche. Die Minecraft-Version ist rot, der Haupttitel goldfarben, der Untertitel mintgrün und die Autorenangabe rosa. Die beiden Trennstriche sind weiß. **Zurücksetzen** stellt die Vorlage mit diesen Farben wieder her.

Am Komparator kennzeichnen `=` und `−` den Vergleichs- und den Subtraktionsmodus. Beim Verstärker zeigen Striche die Verzögerung von einem bis vier Ticks an. Ein Querriegel markiert die Sperre. Auch Hebel, Redstone-Fackel und Stolperdrahthaken haben neue Modelle. Die Redstone-Modelle funktionieren ohne Mods.

Die vier ZIPs liegen nach dem Bau in `outputs/Pre10-Vorschau/`. Wähle im Spiel eine Auflösung aus. Öffne für die beiden Beschreibungszeilen die Datei `Packgenerator.html` aus demselben Ordner im Browser. Wähle deine ZIP, bearbeite die Texte und speichere eine neue ZIP. Die Verarbeitung läuft lokal. In `Redstone.png` siehst du die Modelle in verschiedenen Schaltzuständen.

Klicke in der Generatorvorschau auf ein Wort oder markiere mehrere Wörter in Zeile 2 oder 3. Wähle unter **Wortfarbe** einen Farbpunkt, nutze den Farbwähler oder gib einen Hexwert wie `#66ADFF` ein. Mit **Zeilenfarbe übernehmen** entfernst du die eigene Farbe der Auswahl. Farbige Platzhalter wie `{size}` behalten ihre Farbe, wenn sich ihr Wert ändert.

### Galerie von Azeroth

Alle 51 vorhandenen Gemälde sind neu gestaltet. 15 Motive zeigen die Allianz und 15 die Horde. Pandaren, Dracthyr, Irdene und Haranir haben jeweils zwei gleich große Motive. Die Fraktionsfarben bei Irdenen und Haranir sind eine künstlerische Interpretation. Dazu kommen 19 Szenen mit Jaina, der Lichkönig (2×2) und Al’ars Asche (2×1). Die Motive, Maße und Originalbilder sind im [Bildverzeichnis](work/midnight/Prompts.md) verlinkt.

Öffne nach dem Bau `outputs/Pre10-Vorschau/Gemaelde.html` lokal im Browser. Wähle ein Bild für die Großansicht und den passenden Befehl für den Minecraft-Chat. 47 Motive erscheinen beim normalen Platzieren. Die vier Elementbilder kannst du mit Befehlsrechten gezielt abrufen. Das Ressourcenpaket braucht kein Datenpaket. Andere Spieler sehen die neuen Bilder, wenn sie das Paket ebenfalls nutzen.

Die Texturen verwenden die native Auflösung bis zur gewählten Pixelzahl pro Block, auf ein Vielfaches von 16 abgerundet. Große Motive werden für die 512×-Ausgabe nicht künstlich hochskaliert. Titel und Bildunterschriften sind auf Deutsch und Englisch enthalten.

### Feinschliff für pre.10

Werkstationen haben erkennbare Ein- und Ausgänge. Die Kannenpflanze durchläuft vier sichtbare Wachstumsstufen. Das Runensiegel hat auch auf transparenten Blöcken dieselbe Kontur. 76 Inventarmodelle verwenden eigene Texturen, damit ihre Kanten scharf bleiben und die Transparenz der platzierten Blöcke erhalten bleibt.

Mit den bereits erzeugten pre.10-Arbeitsdateien, den pre.9-Archiven in `work/github-pre9/`, der Kiesvorschau und dem lokal installierten Client 26.3 kannst du die Redstone-Modelle neu bauen und alle vier Pakete prüfen. Die Befehle setzen Python mit Pillow, JDK 25 und Node.js voraus.

```sh
cd work
python redstone10.py
python preview10.py --assemble
python signalcheck10.py
javac -encoding UTF-8 "@rev10/cp.args" CheckWalls10.java
java "@rev10/cp.args" CheckWalls10
python check10.py
python audit10.py
```

`audit10.py` liest die vier fertigen ZIPs und vergleicht ihre Texturpfade und Modellverweise mit der lokalen Java Edition 26.3. Es prüft außerdem Animationen, Rüstungsfarben, Augenmasken und die Deckkraft der Items. Liegt die vorige 128×-ZIP in `outputs/Archiv/Pre10-vor-Feinschliff/`, entsteht der interaktive Vergleich `outputs/Pre10-Vorschau/Feinschliff.html`. Er zeigt die Texturen vor dem Auflegen auf das Modell. Die Darstellung in Bewegung und das Zusammenspiel mit anderen Mods lassen sich erst im Spiel beurteilen.

## Orks, Amboss und Runensiegel in pre.9

Zombies bekommen neu modellierte Orkköpfe mit Hauern und kräftigen Brauen. Die Varianten für Wüste und Wasser tragen eigene Kopfbedeckungen oder Flossen. Dorfbewohner, Golems, Skelette und weitere Mobs erhalten Ergänzungen an den beweglichen Körperteilen. Die Tabelle `Mobmodelle.tsv` ordnet die 163 EMF-Dateien den 90 Mobarten aus Java 26.3 zu. Für diese Geometrie werden **Entity Model Features** und **Entity Texture Features** benötigt.

[Modellvorschau der Köpfe und Ambosse](docs/schmiede.png) · [Alle zehn Abbaustufen](docs/runensiegel.png)

Der Amboss hat ein zulaufendes Horn, eine Stahlbahn und drei Formen mit unterschiedlichen Schäden an den Kanten. Beim Abbau entsteht ein Runensiegel, von dem sich Risse bis zum Blockrand ausbreiten. Alle zehn Stufen sind in Grautönen gezeichnet. Der Block bestimmt die sichtbare Farbe. Amboss und Runensiegel funktionieren ohne Mods.

Für den Bau unter Windows werden JDK 25, Python 3.12 mit Pillow, Node.js, die lokale Installation von Minecraft Java 26.3 mit Fabric, EMF und ETF sowie die vier pre.8-Archive und die zugehörige `SHA256SUMS` in `work/github-pre8/` benötigt. Verwende die ursprünglichen Archivnamen.

```sh
python work/battle9.py
```

In `outputs/` entstehen die vier Pakete und die drehbare Vorschau `World of Minecraft - Battle of Steve - Schmiede und Mobs.html`. Sie zeigt die neuen Teile in Ruhestellung. Rüstungen, Berufskleidung und Animationen können die Ansicht im Spiel verändern.

## Pergament in pre.8

Das Pergament des Rezeptbuchs bildet den Hintergrund aller 26 Inventar- und Werkstattfenster. Leuchtfeuer und Kreativinventar nutzen die korrigierten Abstände aus Java 26.3. Für Hinweisfenster, Eingaben und andere Flächen mit heller Schrift ist das Papier abgedunkelt. Die Hotbar hat eine schmale Pergamentfassung und dunkle Fächer. Die Brotanzeige, das kleine Fadenkreuz und die kurzen Hover-Ecken bleiben erhalten.

Jede Auflösung enthält die Tiermodelle aus pre.7. Für diese Modelle müssen EMF und ETF installiert sein. Die Benutzeroberfläche funktioniert auch ohne Mods. Die Datei `HUD.tsv` in jedem ZIP listet die 198 aktualisierten GUI-Texturen auf.

Für den Bau mit JDK 25 und Python 3.12 mit Pillow werden die vier vollständigen pre.7-Archive und ihre Prüfsummen in `work/github-pre7/` benötigt. Verwende die ursprünglichen Archivnamen. Der Befehl erzeugt die vier eigenständigen ZIPs, eine Übersicht der Menüs und eine Vorschau mit Beispielinventar. Die Auflösungsangabe bezieht sich auf die Welttexturen. GUI-Sprites behalten in allen Ausgaben dieselben Pixelmaße.

```sh
python work/parchment8.py
```

## Tiermodelle in pre.7

Für die zusätzlichen 3D-Modelle werden **Entity Model Features** und **Entity Texture Features** benötigt. Ohne diese Mods verwendet Minecraft seine Standardgeometrie mit den Texturen des Pakets. Die vier Ausgaben enthalten dieselben Modelle. Die Tabelle `Tiermodelle.tsv` in jedem Paket ordnet 97 Modellvarianten den verwendeten JEM-Dateien, Gelenken und 244 Grundtexturen zu.

Kühe, Mooshrooms, Schweine, Katzen, Ozelots, Pandas und Eisbären bekommen neu modellierte Köpfe. Bei den anderen Tieren folgen die neuen Teile den vorhandenen Gelenken. Das gilt etwa für die Flossen der Fische und den Panzer des eingerollten Gürteltiers. Die Offline-Vorschau zeigt die tatsächlichen neuen Teile einzeln. Eine graublaue Hilfsform deutet bei Ergänzungen die Befestigung an.

Die Programme verwenden JDK 25, Python 3.12 mit Pillow, die lokale Installation von Minecraft Java 26.3 unter Windows, Fabric Loader, EMF 3.3.17 und ETF 7.2.11. Für den Bau werden die vier pre.6-Archive im Verzeichnis `work/github-pre6/` mit `SHA256SUMS` und den ursprünglichen Archivnamen erwartet.

```sh
python work/beasts7.py
python work/viewer7.py
```

Der Test prüft die Geometrie in Ruhestellung, die UV-Flächen, die vorbereiteten EMF-Teile und die Archive. Animierte Posen und das Zusammenspiel mit anderen Mods erfordern einen Test im Spiel.

## Modelle und Inventar in pre.6

Die vier Ausgaben enthalten die Überarbeitungen der 30 Prüfpunkte und acht weitere Anpassungen. Vier kleine Goldecken markieren das Fach unter dem Mauszeiger. Das Schaf hat eine separate, färbbare Wollschicht. Die Vorschau zeigt Veränderungen an den Grundtexturen von 311 Mobvarianten. Modellteile wie Schnauzen, Augen und Rüstung können sich darüberlegen.

Für den Bau unter Windows werden JDK 25, Python mit Pillow, die lokale Java Edition 26.3 und die Schriften für die ergänzten Runen benötigt. Die vier gesicherten pre.5-Pakete liegen mit ihren Prüfsummen in `work/github-pre5/`. Verwende die ursprünglichen Archivnamen. Die Programme verarbeiten eigene Grafiken. Der Mobtest vergleicht die Deckung der Modellflächen mit dem lokalen Client.

```sh
python work/renew.py
python work/gallery6.py
cd work
python mobcheck.py 512 256 128 64
```

In jedem ZIP ordnet `Aenderungen.tsv` die überarbeiteten Dateien den 38 Einträgen in [guide6.txt](work/guide6.txt) zu. Nach einem vollständigen Bau erzeugt `python work/renew.py --assemble` die Pakete aus den vorhandenen Masterdateien erneut. Der Offline-Vergleich stellt Texturausschnitte und vereinfachte Modellansichten dar. Im Spiel können sich Beleuchtung und Perspektive unterscheiden.

## Werkzeuge und Einrichtung in pre.5

52 Gegenstände nutzen in der Hand 64 dreidimensionale Modelle. Dazu zählen sechs Werkzeug- und Waffenarten in sieben Materialien sowie zehn weitere Gegenstände. Die Auswahl der Modelle für Angel, Bogen, Armbrust und Pinsel berücksichtigt den jeweiligen Einsatz. Die bisherigen Symbole bleiben im Inventar sichtbar.

Die Truhen erhalten ruhigere Oberflächen und einen gemeinsamen Rand an Deckel und Unterteil. Die Weihnachtsausführung hat tannengrüne Flächen, rote Bänder und einen Messingverschluss. Bei Shulkerkisten ergänzen sich die Aussparungen der beiden Hälften. Die 16 Sitzkissen haben einen eigenen Bezug mit umlaufender Naht und passende Symbole. Alle 16 Bettfarben erhalten helle Leinenkissen.

Für den Bau mit JDK 25 und Python 3.12 werden die ZIPs von [pre.4](https://github.com/Krynlis/world-of-minecraft-battle-of-steve/releases/tag/v2.0.0-pre.4) benötigt.

```sh
gh release download v2.0.0-pre.4 --repo Krynlis/world-of-minecraft-battle-of-steve --pattern "*-26.3-*.zip" --dir work/github-pre4
python work/arsenal.py
```

In `outputs/` entstehen vier eigenständige Pakete und die drehbare Offline-Vorschau `World of Minecraft - Battle of Steve - Atelier.html`. Sie nutzt die Handmodelle aus dem Paket. Die Möbel zeigt sie vereinfacht im geschlossenen Zustand mit eigener Beleuchtung. Für jede Auflösung prüft `CheckSeams.java` die Übergänge an Truhen, die Deckkraft der Shulkerflächen und die Transparenz der Kissen-Symbole. Das Programm erwartet die Pfade der fertigen ZIPs als Argumente. Der optionale Test `ModelCheck.java` benötigt die lokalen Bibliotheken der Java Edition 26.3 und das Verzeichnis mit den generierten Modelldaten.

## Materialabgleich und Spitzhacken in pre.4

62 Blocktexturen sind an ihre jeweilige Materialfamilie angeglichen. Die Gravuren erhalten Farbe und Struktur des Baustoffs. Die [Änderungsliste](work/adjustments.tsv) nennt für jede geänderte Textur das Referenzmaterial. Alle sieben Spitzhacken werden aus einer 1.254 × 1.254 Pixel großen Vorlage berechnet. In der Ego-Perspektive entfällt die Extrusion der Pixelkanten.

Zum Erstellen der vier Pakete mit JDK 25 und Python 3.12 dienen die vier ZIPs von [pre.3](https://github.com/Krynlis/world-of-minecraft-battle-of-steve/releases/tag/v2.0.0-pre.3) als Ausgangspunkt.

```sh
gh release download v2.0.0-pre.3 --repo Krynlis/world-of-minecraft-battle-of-steve --pattern "*-26.3-*.zip" --dir work/github-pre3
python work/refine.py
```

Die erzeugten ZIPs in `outputs/` ersetzen gleichnamige Ausgaben. Für die Blockübersicht erst `BlockSurvey.java` im Ordner `work/` kompilieren, dann für den 128×-Stand `java BlockSurvey survey-pre4 "../outputs/World of Minecraft - Battle of Steve - 128x.zip"` und `python comparison.py` ausführen.

## Neue Gestaltung im dritten Zwischenstand

| Stein | Kupfererz | Eichenholz | Bretter | Erde |
|:---:|:---:|:---:|:---:|:---:|
| ![Stein](docs/stone.png) | ![Kupfer](docs/copper_ore.png) | ![Eiche](docs/oak_log.png) | ![Bretter](docs/oak_planks.png) | ![Erde](docs/dirt.png) |

Die Welt erhält weichere Farbübergänge und weniger Kontrast. Die Spitzhacken besitzen eine eigene Kontur, und die Transparenz aller Gegenstände wird nach der Skalierung auf zwei Werte begrenzt. Der Zauberschimmer ist schwächer. Vier feine Spitzen bilden das neue Fadenkreuz.

Gras, Erde und Stein haben jeweils vier gleich ausgerichtete Varianten mit gemeinsamen Rändern. Auch die Erzadern wechseln ihre Anordnung. Zufällige Drehungen und Spiegelungen entfallen bei den betreffenden Bodenblöcken. Verschneite Flächen und die Platzierungsrichtung von Tiefenschiefer bleiben erhalten.

Die Hungeranzeige zeigt Brotlaibe. Beim Hunger-Effekt färben sie sich olivgrün.

![Volles Brot](docs/food_full.png) ![Halbes Brot](docs/food_half.png) ![Leerer Platz](docs/food_empty.png) · ![Volles Brot mit Hunger](docs/food_full_hunger.png) ![Halbes Brot mit Hunger](docs/food_half_hunger.png) ![Leerer Platz mit Hunger](docs/food_empty_hunger.png)

## Downloads

Der [erste öffentliche Zwischenstand](https://github.com/Krynlis/world-of-minecraft-battle-of-steve/releases/tag/v2.0.0-pre.1) ist die Basis für die neuere Gestaltung in diesem Quellcode. Die dort abgelegten ZIPs zeigen noch das ursprüngliche HUD.

Wähle die ZIP einer Auflösung, lege sie ungeöffnet in `resourcepacks` und aktiviere sie unter **Optionen → Ressourcenpakete**. Deaktiviere andere Ausgaben des Pakets. Die automatisch erzeugten Quellcode-Archive sind für die Entwicklung gedacht.

| Variante | Einsatz |
| --- | --- |
| 64× | Kleinster Speicherbedarf |
| 128× | Mittlere Detailstufe |
| 256× | Hohe Auflösung |
| 512× | Größte Ausgabe, sehr hoher Grafikspeicherbedarf und Texturatlas mit 32.768 Pixeln Seitenlänge |

Die Auflösung bezeichnet ein Einzelbild einer Block- oder Gegenstandstextur. Figuren, Schrift und Benutzeroberflächen haben eigene Abmessungen. Ein Teil der 512×-Motive basiert auf skalierten Vorlagen mit zusätzlicher Feinstruktur.

## Aus dem Inventar

| Schärfe | Reparatur | Effizienz | Schneeball | Schwefelwürfeleimer |
|:---:|:---:|:---:|:---:|:---:|
| ![Blauer Einband](work/scaled/128/item/runefall/sharpness.png) | ![Grüner Einband](work/scaled/128/item/runefall/mending.png) | ![Gelber Einband](work/scaled/128/item/runefall/efficiency.png) | ![Schneeball](work/scaled/128/item/snowball.png) | ![Eimer](work/scaled/128/item/sulfur_cube_bucket.png) |

Jede der 43 Verzauberungen besitzt einen eigenen Einband. Bei mehreren Zaubern entscheidet der erste Treffer in [der Farbliste](work/enchants.txt), unabhängig von der Stufe.

Für ausgewählte Mobs sind zusätzliche Leuchttexturen mit [Entity Texture Features](https://github.com/Traben-0/Entity_Texture_Features) enthalten. Die Basispakete funktionieren ohne diese Erweiterung.

## Projektaufbau

- `work/` enthält die Java2D-Generatoren, Bildvorlagen, Hilfsskripte und Gestaltungsnotizen. Die Bildvorlagen entstanden mit Unterstützung von OpenAI-Bildgenerierung.
- `index.tsv`, `layout.tsv` und `cells_*.txt` enthalten die Grundlagen für Pfade, Modellflächen und Schriftbelegungen.
- `Scale.java` erzeugt die Auflösungen. `BattleOfSteve.java`, `Books.java` und `Glow.java` gestalten Schrift, Buchvarianten und Leuchteffekte.
- `assemble.py` erstellt die Zwischenpakete mit dem Zusatz „Basis“. `release.py` setzt die fertigen Pakete zusammen.
- `SHA256SUMS` enthält die Prüfsummen der umbenannten GitHub-Downloads von pre.10 einschließlich der Galerie.

### Dritten Zwischenstand aus dem ersten erstellen

Das Update benötigt JDK 25 und Python 3.12 mit Standardbibliothek. Die folgenden Befehle im Projektstamm laden mit der GitHub CLI das 128×-Basispaket herunter und erzeugen die neue ZIP in `outputs/`.

```sh
gh release download v2.0.0-pre.1 --repo Krynlis/world-of-minecraft-battle-of-steve --pattern "*-26.3-128x.zip" --dir work/github-release
python work/refresh.py 128
```

Für eine andere Auflösung ersetze die Zahl in beiden Befehlen. Das Programm übernimmt die Basispaket-Datei unverändert als Eingabe und ersetzt eine bereits vorhandene gleichnamige Ausgabe in `outputs/`. Die Änderungen liegen in [Recast.java](work/Recast.java), [Cutout.java](work/Cutout.java), [PickaxeModel.java](work/PickaxeModel.java), [BreadHud.java](work/BreadHud.java) und [Ground.java](work/Ground.java). Die Blockzustände entstehen in [refresh.py](work/refresh.py).

Nach dem Bau der 128×-Variante erzeugt `python showcase.py` aus dem Ordner `work/` eine interaktive HTML-Vorschau mit beiden Ständen.

Für den ursprünglichen vollständigen Grafikaufbau wurden außerdem lokale Schriften wie Palatino Linotype und Bookman Old Style verwendet. Minecraft-Client und Systemschriften sind nicht Teil des Repositorys.

Inoffizielles Fanprojekt. Es besteht keine Verbindung zu Mojang, Microsoft oder Blizzard.
