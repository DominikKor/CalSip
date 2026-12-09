import java.util.Scanner;
import java.util.concurrent.TimeUnit;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

public class CalSip {
    public static int kalorientagesgrenze;
    public static int nochFreieKalorien;
    public static double wasserbedarfInLiternAmTag;

    public static float weightKilo;
    public static int heightCentimeters;
    public static int ageYears;

    // Verfügbare Ziel-Modi:
    public enum Ziel {
        HALTEN, ABNEHMEN, ZUNEHMEN
    };

    // Aktuell gewählter Ziel-Modus (Standart ist Halten):
    public static Ziel zielModus = Ziel.HALTEN;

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

        while (true) {
            System.out.println("Was möchten Sie tun?");
            System.out.println();

            System.out.println("1. Eine Mahlzeit eingeben (In Kalorien)");
            System.out.println("Dann geben Sie bitte 1 ein.");
            System.out.println();

            System.out.println("1.2. Ausgabe der noch freien Kalorienanzahl.");
            System.out.println("Dann gebn sie bitte 10 ein.");
            System.out.println();

            System.out.println("1.3. Ausgabe der Kalorientagesgrenze.");
            System.out.println("Dann gben Sie bitte 11 ein.");
            System.out.println();

            System.out.println("2. Ihre Körpergrunddaten ändern");
            System.out.println("Dann geben Sie bitte 2 ein.");
            System.out.println();

            System.out.println("3. Ihr Ziel ändern (Halten, Abnehmen, Zunehmen)");
            System.out.println("Dann geben Sie bitte 3 ein.");
            System.out.println();

            System.out.println("4. Ihren Wasserbedard pro Tag ermittel lassen.");
            System.out.println("Dann geben Sie bitte 4 ein.");
            System.out.println();

            System.out.println("4.2. Ihr Wasserbearf pro Tag ausgeben lassen");
            System.out.println("Dann geben Sie bitte 40 ein.");
            System.out.println();

            System.out.println("Um das Programm zu beenden, geben Sie bitte \"A\" ein.");
            System.out.println();

            System.out.println("====================================");
            System.out.print("Geben Sie hier ihre Auswahl ein: ");

            String taste = scanner.next();

            System.out.println("====================================");

            //Das ganze musste ach als Swich Case, als kuerzere Variante, funktionieren.(Richard)
            if (taste.equals("1")) {
                // Ruft die Methode auf, in der man die zu sich genommenen Kalorien eintragen
                // kann und der noch freie Betrag zurückgegeben wird.
                nochFreieKalorien = kalorieneingabe();
                if (nochFreieKalorien <= 0) {
                    System.out.println("Achtung! Sie haben Ihre heutige Kalorienhöchstgrenze erreicht.");
                } else {
                    System.out.println("Sie dürfen noch " + nochFreieKalorien
                            + " Kalorien zu sich nehmen, bevor Sie Ihre heutige Höchstmenge erreichen.");
                }
            }

            else if (taste.equals("2")) {
                // Ruft die Methode auf, in der man die Körperdaten eingeben kann und die die
                // Kalorienanzahl berechnet, wie viele man essen darf, und beides speichert.
                koerperDatenInitialisieren();
            }

            else if (taste.equals("3")) {
                zielModusWaehlen(scanner);
                System.out.println("Ihr Ziel wurde gespeichert: " + zielModus);
                // TODO: Erhaltungsbedarf feht noch...
            }

            else if (taste.equals("4")) {
                wasserbedarfProTag();
                System.out.println("Ihr Wasserbedarf pro Tag beträgt " + wasserbedarfInLiternAmTag + "Liter.");
            }

            else if (taste.equals("40")) {
                System.out.println("Ihr Wasserbedarf pro Tag beträgt " + wasserbedarfInLiternAmTag + "Liter.");
            }

            else if (taste.equals("10")) {
                System.out.println("Sie bürfen noch " + nochFreieKalorien + "Kalorien zu sich nehmen.");
            }

            else if (taste.equals("11")) {
                System.out.println("Ihre Kalorientagesgrenze liegt bei " + kalorientagesgrenze + " Kalorien am Tag.");
            }

            else if (taste.equalsIgnoreCase("a")) {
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

    private static void loadFile() {
        JSONObject json;
        String fileName = "user.json";
        File f = new File(fileName);
        
        // Datei einlesen falls users.json existiert, sonst leeres JSON Objekt erstellen
        // Der Inhalt der Datei wird als JSONObject dargestellt, mit dem dann hier gearbeitet werden kann.
        if (f.exists()) {
            try {
                InputStream is = new FileInputStream(fileName);

                String jsonTxt;
                try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8.name())) {
                    jsonTxt = scanner.useDelimiter("\\A").next();
                }
                json = new JSONObject(jsonTxt);
            } catch (FileNotFoundException e) {
                System.out.println("Datei konnte nicht geöffnet werden.");
                return;
            }
        } else {
            json = new JSONObject();
        }

        weightKilo = json.getFloat("weightKilo");
        heightCentimeters = json.getInt("heightCentimeters");
        ageYears = json.getInt("ageYears");
    }

    private static void saveFile() {
        JSONObject json = new JSONObject();
        String fileName = "user.json";
        
        json.put("weightKilo", weightKilo);
        json.put("heightCentimeters", heightCentimeters);
        json.put("ageYears", ageYears);

        // Datei schreiben und schließen
        try (FileWriter file = new FileWriter(fileName)) {
            file.write(json.toString());
            file.flush();

        } catch (IOException e) {
            e.fillInStackTrace();
        }
    }

    public static void koerperDatenInitialisieren() {
 

    }

    public static int kalorieneingabe() {
        Scanner scanner = new Scanner(System.in);
        // "Integer.parseInt()" wandelt den String in einen int um.
        int zusichgenommeneKalorien = Integer.parseInt(scanner.next());
        int ergebnis = nochFreieKalorien - zusichgenommeneKalorien;
        scanner.close();
        return ergebnis;
    }

    public static void wasserbedarfProTag() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Geben sie ihr Körpergewicht in Kilogramm ein: ");
        int körpergewichtInKilogramm = scanner.nextInt();
        scanner.close();

        /*
         * Konsoleneingabe: Scanner ist eine Möglichkeit in Java um einen Input eines
         * Users zu bekommen. Hier wird ein Objekt "scanner" erschaffen und die nächste
         * eingegebene Ganzzahl dem Körpergewicht zugeschrieben.
         */

        // 0.0325 Liter pro Kilogramm ist ein Richtwert von der "Techniker Krankenkasse"
        double wasserbedarfInLitern = körpergewichtInKilogramm * 0.0325;
        // Berechnung erfolg mit Double, da mit Kommazahlen gearbeitet wird.

        wasserbedarfInLitern = (int) (wasserbedarfInLitern * 100);
        wasserbedarfInLitern = wasserbedarfInLitern / 100;
        wasserbedarfInLiternAmTag = wasserbedarfInLitern;

        //System.out.println("Der Wasserbedarf pro Tag (in Litern) beträgt für sie: " + wasserbedarfInLitern); //Dopplung
        // Wasserbedarf wird ausgegeben.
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
            } else if (eingabe.equals("2")) {
                zielModus = Ziel.ABNEHMEN;
            } else if (eingabe.equals("3")) {
                zielModus = Ziel.ZUNEHMEN;
            } else {
                System.out.println("Ungültige Eingabe. Bitte 1, 2 oder 3 eingeben.");
            }
        }
    }

    // Berechnung des Erhaltungsbedarft mit gewähltem Ziel-Modus
    public static int berechneZielKalorien(int erhaltung) {
        if (zielModus == Ziel.ABNEHMEN) {
            int defizit = begrenzen((int) Math.round(erhaltung * DEFIZIT_ANTEIL), MIN_DEFIZIT, MAX_DEFIZIT);
            return Math.max(erhaltung - defizit, MIN_ZIEL);
        }
        if (zielModus == Ziel.ZUNEHMEN) {
            int plus = begrenzen((int) Math.round(erhaltung * UEBERSCHUSS_ANTEIL), MIN_UEBERSCHUSS, MAX_UEBERSCHUSS);
            return erhaltung + plus;
        }
        return erhaltung;
    }

    // begrenzt einen Wert auf den Bereich zwischen min und max:
    private static int begrenzen(int wert, int min, int max) {
        return Math.max(min, Math.min(max, wert));
    }
}
