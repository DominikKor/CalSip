# CalSip

Ein kleines Konsolenprogramm, mit dem man im Blick behält, wie viel man am Tag gegessen und getrunken hat. CalSip berechnet aus Gewicht, Größe und Alter, wie viele Kalorien und wie viel Wasser man pro Tag braucht, und zieht dann alles ab, was man im Laufe des Tages einträgt.

Entstanden ist das Ganze als Gruppenprojekt von Aaron, Nico, Richard und Dominik in Programmieren 1.

## Starten

Man braucht Java 17 oder neuer. Die JSON-Bibliothek liegt schon im Ordner `lib/`.

**In VS Code:** Ordner öffnen, `CalSip.java` öfnnen und oben bei `main` auf „Run“ klicken. VS Code findet die .jar der JSON-Bibliothek in `lib/` von alleine.

**Im Terminal** (im Projektordner):

```bash
javac -cp lib/json-20260814.jar CalSip.java
java -cp .:lib/json-20260814.jar CalSip
```

Unter Windows beim zweiten Befehl `;` statt `:` nehmen.

## Was man machen kann

Beim allerersten Start fragt CalSip nach Gewicht, Größe und Alter. Danach kommt das Hauptmenü:

| Eingabe | Was passiert |
|---|---|
| `1` | Mahlzeit eintragen (in Kalorien) |
| `11` | Anzeigen, wie viele Kalorien heute noch frei sind |
| `12` | Kalorientagesgrenze anzeigen |
| `2` | Körperdaten ändern (Gewicht, Größe, Alter) |
| `3` | Ziel ändern: Gewicht halten, abnehmen oder zunehmen |
| `4` | Täglichen Wasserbedarf anzeigen |
| `41` | Getrunkenes Wasser eintragen (in Litern) |
| `42` | Anzeigen, wie viel man heute noch trinken sollte |
| `A` | Programm beenden |

Kommazahlen bitte mit Punkt eingeben, also `72.5` und nicht `72,5`.

## Wie gerechnet wird

- **Erhaltungsbedarf:** Grundumsatz nach der Mifflin-St-Jeor-Formel, mal 1.4 für eher wenig Bewegung. Weil wir kein Geschlecht abfragen, nehmen wir den Mittelwert aus der Formel für Männer und Frauen.
- **Kalorientagesgrenze:** Hängt vom Ziel ab.
  - Halten: genau der Erhaltungsbedarf.
  - Abnehmen: 15 % weniger, aber mindestens 300 und höchstens 500 kcal weniger. Nie unter 1200 kcal.
  - Zunehmen: 10 % mehr, aber mindestens 200 und höchstens 400 kcal mehr.
- **Wasserbedarf:** 0,0325 Liter pro Kilogramm Körpergewicht (Richtwert der Techniker Krankenkasse).

Wenn man mitten am Tag das Ziel oder die Körperdaten ändert, bleibt alles erhalten, was man an dem Tag schon gegessen oder getrunken hat.

## Speichern

Alle Daten landen in `user.json` im Projektordner. Dadurch ist nach einem Neustart alles noch da. Am nächsten Tag werden die freien Kalorien und das noch zu trinkende Wasser automatisch wieder auf den vollen Tageswert gesetzt.

Wer von vorne anfangen will (oder nach einem Update eine Fehlermeldung beim Start bekommt), löscht einfach die `user.json`. Beim nächsten Start werden die Körperdaten dann neu abgefragt.
