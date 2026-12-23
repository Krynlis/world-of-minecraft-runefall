<p align="center">
  <img src="work/build/pack.png" width="144" alt="Wappen von Runefall">
</p>

# World of Minecraft – Runefall

Ein Fantasy-Ressourcenpaket für **Minecraft Java Edition 26.3**. Runefall verbindet bemalte Oberflächen, Leder und Metallbeschläge mit farbigen Edelsteinen, einer eigenen Benutzeroberfläche und hochaufgelöster Serifenschrift.

## Downloads

[Alle Versionen und Downloads](https://github.com/Krynlis/world-of-minecraft-runefall/releases)

Wähle die ZIP einer Auflösung, lege sie ungeöffnet in `resourcepacks` und aktiviere sie unter **Optionen → Ressourcenpakete**. Deaktiviere andere Ausgaben von Runefall. Die automatisch erzeugten Quellcode-Archive sind für die Entwicklung gedacht.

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
- `Scale.java` erzeugt die Auflösungen. `Runefall.java`, `Books.java` und `Glow.java` gestalten Schrift, Buchvarianten und Leuchteffekte.
- `assemble.py` erstellt die Zwischenpakete unter dem früheren Arbeitstitel. `release.py` setzt die fertigen Runefall-Pakete zusammen.
- `SHA256SUMS` gehört zu den vier Release-Dateien des jeweiligen Stands.

Für die Grafikwerkzeuge wurden Java 25 und Python 3.12 unter Windows verwendet. Schriften wie Palatino Linotype und Bookman Old Style werden lokal benötigt. Die Clientdateien von Minecraft und installierte Systemschriften sind nicht Teil des Repositorys. Für eine exakte Wiederherstellung eines Packstands nutze die ZIPs am zugehörigen Release.

Inoffizielles Fanprojekt. Es besteht keine Verbindung zu Mojang, Microsoft oder Blizzard.
