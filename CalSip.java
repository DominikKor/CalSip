import java.util.Scanner;
import java.util.concurrent.TimeUnit;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import org.json.JSONObject;

public class CalSip {
    // 
    // Benutzerspezifische Variablen
    // Diese werden in user.json gespeichert
    // 
    public static int kalorientagesgrenze;
    public static int nochFreieKalorien;
    public static double wasserbedarfInLiternAmTag;
    public static double nochZuTrinkenInLitern;
    public static float gewichtInKilo;
    public static int groesseInZentimetern;
    public static int alterInJahren;

    public enum Ziel {
        HALTEN, ABNEHMEN, ZUNEHMEN  // Verfügbare Ziel-Modi
    };
    // Aktuell gewählter Ziel-Modus (Standard ist Halten):
    public static Ziel zielModus = Ziel.HALTEN;

    //
    // Unveränderliche Konstanten für Berechnungen
    // 
    // Abnehmen: Anteil der abgezogen wird (Richtwert 15%):
    public static final double DEFIZIT_ANTEIL = 0.15;
    private static final int MIN_DEFIZIT = 300;
    private static final int MAX_DEFIZIT = 500;

    // Zunehmen: Anteil der addiert wird (Richtwert 10 %):
    private static final double UEBERSCHUSS_ANTEIL = 0.10;
    private static final int MIN_UEBERSCHUSS = 200;
    private static final int MAX_UEBERSCHUSS = 400;

    // Untergrenze für Kalorienziel, damit Defizit gesund bleibt:
    private static final int MIN_ZIEL = 1200;

    public static void main(String[] args) {

        System.out.println("Hallo und Willkommen bei CalSip!");

        Scanner scanner = new Scanner(System.in);

        // Lädt die gespeicherten Benutzerdaten bzw. initialisiert diese beim ersten Start
        dateiLaden(scanner);

        while (true) {
            hauptmenueAusgeben();

            String auswahl = scanner.next();

            System.out.println("====================================");

            if (auswahl.equals("1")) {
                // Ruft die Methode auf, in der man die zu sich genommenen Kalorien eintragen
                // kann und der noch freie Betrag zurückgegeben wird.
                nochFreieKalorien = kalorieneingabe(scanner);
                if (nochFreieKalorien <= 0) {
                    System.out.println("Achtung! Sie haben Ihre heutige Kalorienhöchstgrenze erreicht.");
                } else {
                    System.out.println("Sie dürfen noch " + nochFreieKalorien
                            + " Kalorien zu sich nehmen, bevor Sie Ihre heutige Höchstmenge erreichen.");
                }

                dateiSpeichern();
            }
            
            else if (auswahl.equals("11")) {
                System.out.println("Sie dürfen noch " + nochFreieKalorien + " Kalorien zu sich nehmen.");
            }
            
            else if (auswahl.equals("12")) {
                System.out.println("Ihre Kalorientagesgrenze liegt bei " + kalorientagesgrenze + " Kalorien am Tag.");
            }

            else if (auswahl.equals("2")) {
                // Ruft die Methode auf, in der man die Körperdaten eingeben kann und die die
                // Kalorienanzahl berechnet, wie viele man essen darf, und beides speichert.

                // Die bereits eingenommen Kalorien sollen gespeichert bleiben
                int bereitsEingenommeneKalorien = kalorientagesgrenze - nochFreieKalorien;
                // Genauso soll das bereits getrunkene Wasser erhalten bleiben
                double bereitsGetrunkenInLitern = wasserbedarfInLiternAmTag - nochZuTrinkenInLitern;
                koerperDatenInitialisieren(scanner);
                nochFreieKalorien = kalorientagesgrenze - bereitsEingenommeneKalorien;
                nochZuTrinkenInLitern = Math.round((wasserbedarfInLiternAmTag - bereitsGetrunkenInLitern) * 100) / 100.0;

                dateiSpeichern();
            }

            else if (auswahl.equals("3")) {
                zielModusWaehlen(scanner);
                System.out.println("Ihr Ziel wurde gespeichert: " + zielModus);

                // Die bereits eingenommen Kalorien sollen gespeichert bleiben nachdem das Ziel verändert wird
                int bereitsEingenommeneKalorien = kalorientagesgrenze - nochFreieKalorien;
                kalorientagesgrenze = berechneZielKalorien(berechneErhaltungsbedarf());
                nochFreieKalorien = kalorientagesgrenze - bereitsEingenommeneKalorien;

                dateiSpeichern();
            }

            else if (auswahl.equals("4")) {
                wasserbedarfProTagBerechnen();
                System.out.println("Ihr Wasserbedarf pro Tag beträgt " + wasserbedarfInLiternAmTag + " Liter.");
            }

            else if (auswahl.equals("41")) {
                // Ruft die Methode auf, in der man das getrunkene Wasser eintragen kann
                // und die noch zu trinkende Menge zurückgegeben wird.
                nochZuTrinkenInLitern = wassereingabe(scanner);
                if (nochZuTrinkenInLitern <= 0) {
                    System.out.println("Super! Sie haben Ihren heutigen Wasserbedarf erreicht.");
                } else {
                    System.out.println("Sie sollten heute noch " + nochZuTrinkenInLitern + " Liter trinken.");
                }

                dateiSpeichern();
            }

            else if (auswahl.equals("42")) {
                System.out.println("Sie sollten heute noch " + nochZuTrinkenInLitern + " Liter trinken.");
            }

            else if (auswahl.equalsIgnoreCase("a")) {
                break;
            }

            else {
                System.out.println("Ungültige Eingabe.");

                // 1 Sekunde warten
                try {
                    TimeUnit.SECONDS.sleep(1);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        System.out.print("CalSip wurde beendet. Wir wünschen noch einen schönen Tag und bleiben Sie gesund.");

        scanner.close();
    }

    // Gibt das Hauptmenü aus. Die Auswahl des Benutzers wird in der main-Methode verarbeitet.
    private static void hauptmenueAusgeben() {
        System.out.println("Was möchten Sie tun?");
        System.out.println();

        System.out.println("1. Eine Mahlzeit dokumentieren (In Kalorien)");
        System.out.println("Dann geben Sie bitte 1 ein.");
        System.out.println();

        System.out.println("1.1. Ausgabe der noch freien Kalorienanzahl heute");
        System.out.println("Dann geben sie bitte 11 ein.");
        System.out.println();

        System.out.println("1.2. Ausgabe der Kalorientagesgrenze");
        System.out.println("Dann geben Sie bitte 12 ein.");
        System.out.println();

        System.out.println("2. Ihre Körpergrunddaten ändern");
        System.out.println("Dann geben Sie bitte 2 ein.");
        System.out.println();

        System.out.println("3. Ihr Ziel ändern (Halten, Abnehmen, Zunehmen)");
        System.out.println("Dann geben Sie bitte 3 ein.");
        System.out.println();

        System.out.println("4. Ihren täglichen Wasserbedarf ermitteln lassen");
        System.out.println("Dann geben Sie bitte 4 ein.");
        System.out.println();

        System.out.println("4.1. Getrunkenes Wasser dokumentieren (In Litern)");
        System.out.println("Dann geben Sie bitte 41 ein.");
        System.out.println();

        System.out.println("4.2. Ausgabe der heute noch zu trinkenden Wassermenge");
        System.out.println("Dann geben Sie bitte 42 ein.");
        System.out.println();

        System.out.println("Um das Programm zu beenden, geben Sie bitte \"A\" ein.");
        System.out.println();

        System.out.println("====================================");
        System.out.print("Geben Sie hier Ihre Auswahl ein: ");
    }

    // Die Benutzerdaten werden aus user.json geladen und in der Klasse gespeichert
    private static void dateiLaden(Scanner scanner) {
        JSONObject json;
        String dateiName = "user.json";
        File datei = new File(dateiName);
        
        // Datei einlesen falls user.json existiert, sonst werden die Körperdaten abgefragt.
        // Der Inhalt der Datei wird als JSONObject dargestellt, mit dem dann hier gearbeitet werden kann.
        if (datei.exists()) {
            try {
                InputStream eingabeStream = new FileInputStream(dateiName);

                String jsonText;
                try (Scanner dateiScanner = new Scanner(eingabeStream, StandardCharsets.UTF_8.name())) {
                    jsonText = dateiScanner.useDelimiter("\\A").next();
                }
                json = new JSONObject(jsonText);
            } catch (FileNotFoundException e) {
                System.out.println("Datei konnte nicht geöffnet werden.");
                return;
            }
        } else {
            // Datei existiert noch nicht, erster Start: erst Ziel, dann Körperdaten abfragen,
            // damit die Kalorientagesgrenze direkt zum gewählten Ziel passt
            zielModusWaehlen(scanner);
            koerperDatenInitialisieren(scanner);
            return;
        }

        gewichtInKilo = json.getFloat("gewichtInKilo");
        groesseInZentimetern = json.getInt("groesseInZentimetern");
        alterInJahren = json.getInt("alterInJahren");
        kalorientagesgrenze = json.getInt("kalorientagesgrenze");
        nochFreieKalorien = json.getInt("nochFreieKalorien");
        wasserbedarfInLiternAmTag = json.getDouble("wasserbedarfInLiternAmTag");
        nochZuTrinkenInLitern = json.getDouble("nochZuTrinkenInLitern");

        switch (json.getInt("zielModus")) {
            case 1:
                zielModus = Ziel.HALTEN;
                break;
            case 2:
                zielModus = Ziel.ABNEHMEN;
                break;
            case 3:
                zielModus = Ziel.ZUNEHMEN;
                break;
            default:
                zielModus = Ziel.HALTEN;
        }

        // Datum prüfen, bei neuem Tag nochFreieKalorien und nochZuTrinkenInLitern zurücksetzen
        if (!json.getString("datum").equals(LocalDate.now().toString())) {
            nochFreieKalorien = kalorientagesgrenze;
            nochZuTrinkenInLitern = wasserbedarfInLiternAmTag;
            dateiSpeichern();
        }
    }

    // Die Benutzerdaten aus der Klasse werden in der user.json-Datei gespeichert,
    // damit diese einen Neustart überdauern
    private static void dateiSpeichern() {
        JSONObject json = new JSONObject();
        String dateiName = "user.json";
        
        json.put("gewichtInKilo", gewichtInKilo);
        json.put("groesseInZentimetern", groesseInZentimetern);
        json.put("alterInJahren", alterInJahren);
        json.put("kalorientagesgrenze", kalorientagesgrenze);
        json.put("nochFreieKalorien", nochFreieKalorien);
        json.put("wasserbedarfInLiternAmTag", wasserbedarfInLiternAmTag);
        json.put("nochZuTrinkenInLitern", nochZuTrinkenInLitern);

        // Datum speichern um am nächsten Tag zurückzusetzen
        json.put("datum", LocalDate.now().toString());

        switch (zielModus) {
            case HALTEN:
                json.put("zielModus", 1);
                break;
            case ABNEHMEN:
                json.put("zielModus", 2);
                break;
            case ZUNEHMEN:
                json.put("zielModus", 3);
                break;
            default:
                json.put("zielModus", 1);
        }

        // Datei schreiben und schließen
        try (FileWriter schreiber = new FileWriter(dateiName)) {
            schreiber.write(json.toString());
            schreiber.flush();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Fragt die Körperdaten ab, berechnet die Kalorientagesgrenze und speichert die Daten.
    public static void koerperDatenInitialisieren(Scanner scanner) {
        System.out.print("Gewicht in kg (z.B. 72.5): ");
        gewichtInKilo = Float.parseFloat(scanner.next());
        System.out.print("Größe in cm: ");
        groesseInZentimetern = Integer.parseInt(scanner.next());
        System.out.print("Alter in Jahren: ");
        alterInJahren = Integer.parseInt(scanner.next());

        kalorientagesgrenze = berechneZielKalorien(berechneErhaltungsbedarf());
        nochFreieKalorien = kalorientagesgrenze;

        // Berechnet Wasserbedarf auf Basis der angegebenen Körperwerte und speichert diesen in der Klasse
        wasserbedarfProTagBerechnen();
        nochZuTrinkenInLitern = wasserbedarfInLiternAmTag;

        System.out.println("Ihre Kalorientagesgrenze liegt bei " + kalorientagesgrenze + " Kalorien am Tag.");
        dateiSpeichern();
    }

    // Berechnet den Erhaltungsbedarf (Kalorien pro Tag, um das Gewicht zu halten):
    // Grundumsatz nach Mifflin-St-Jeor (ohne Geschlecht, daher -78) mal 1.4 für wenig Bewegung
    private static int berechneErhaltungsbedarf() {
        return (int) (1.4 * (10 * gewichtInKilo + 6.25 * groesseInZentimetern - 5 * alterInJahren - 78));
    }

    // Dokumentiert eine Mahlzeit und passt die freien Kalorien an.
    public static int kalorieneingabe(Scanner scanner) {
        System.out.print("Geben Sie hier die eingenommenen Kalorien ein: ");

        // "Integer.parseInt()" wandelt den String in einen int um.
        int zusichgenommeneKalorien = Integer.parseInt(scanner.next());

        int ergebnis = nochFreieKalorien - zusichgenommeneKalorien;

        return ergebnis;
    }

    // Dokumentiert getrunkenes Wasser und passt das noch zu trinkende Wasser an.
    public static double wassereingabe(Scanner scanner) {
        System.out.print("Geben Sie hier die getrunkene Menge in Litern ein (z.B. 0.5): ");

        // "Double.parseDouble()" wandelt den String in einen double um.
        double getrunkeneLiter = Double.parseDouble(scanner.next());

        // Auf 2 Nachkommastellen runden, sonst entstehen Werte wie 1.9799999
        double ergebnis = Math.round((nochZuTrinkenInLitern - getrunkeneLiter) * 100) / 100.0;

        return ergebnis;
    }

    // Berechnet anhand den täglichen Wasserbedarf des Benutzers anhand dessen Gewichts.
    public static void wasserbedarfProTagBerechnen() {
        // 0.0325 Liter pro Kilogramm ist ein Richtwert von der "Techniker Krankenkasse"
        double wasserbedarfInLitern = gewichtInKilo * 0.0325;

        // Berechnung erfolgt mit Double, da mit Kommazahlen gearbeitet wird.
        wasserbedarfInLitern = (int) (wasserbedarfInLitern * 100);
        wasserbedarfInLitern = wasserbedarfInLitern / 100;
        wasserbedarfInLiternAmTag = wasserbedarfInLitern;
    }

    // lässt den Nutzer seinen Ziel-Modus wählen und speichert es
    // (ungültige Eingabe wird erneut gefragt)
    public static void zielModusWaehlen(Scanner scanner) {
        while (true) {
            System.out.println("Welches Ziel verfolgen Sie?");
            System.out.println("1 = Gewicht halten");
            System.out.println("2 = Abnehmen");
            System.out.println("3 = Zunehmen (Muskelaufbau)");
            String eingabe = scanner.next();

            if (eingabe.equals("1")) {
                zielModus = Ziel.HALTEN;
                break;
            } else if (eingabe.equals("2")) {
                zielModus = Ziel.ABNEHMEN;
                break;
            } else if (eingabe.equals("3")) {
                zielModus = Ziel.ZUNEHMEN;
                break;
            } else {
                System.out.println("Ungültige Eingabe. Bitte 1, 2 oder 3 eingeben.");
            }
        }
    }

    // Berechnet aus dem Erhaltungsbedarf die Kalorientagesgrenze für den gewählten Ziel-Modus
    public static int berechneZielKalorien(int erhaltungsbedarf) {
        if (zielModus == Ziel.ABNEHMEN) {
            int defizit = begrenzen((int) Math.round(erhaltungsbedarf * DEFIZIT_ANTEIL), MIN_DEFIZIT, MAX_DEFIZIT);
            return Math.max(erhaltungsbedarf - defizit, MIN_ZIEL);
        }
        if (zielModus == Ziel.ZUNEHMEN) {
            int plus = begrenzen((int) Math.round(erhaltungsbedarf * UEBERSCHUSS_ANTEIL), MIN_UEBERSCHUSS, MAX_UEBERSCHUSS);
            return erhaltungsbedarf + plus;
        }
        return erhaltungsbedarf;
    }

    // begrenzt einen Wert auf den Bereich zwischen min und max:
    private static int begrenzen(int wert, int min, int max) {
        return Math.max(min, Math.min(max, wert));
    }
}
