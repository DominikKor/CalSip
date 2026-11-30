import java.util.Scanner;

public class CalSip {
    public static int kalorientagesgrenze;
    public static int nochFreieKalorien;
    //Verfügbare Ziel-Modi:
    public enum Ziel {HALTEN, ABNEHMEN, ZUNEHMEN};
    //Aktuell gewählter Ziel-Modus (Standart ist Halten):
    public static Ziel zielModus = Ziel.HALTEN;

    //Abnehmen: Anteil der abgezogen wird (Richtwert 15%):
    public static final double DEFIZIT_ANTEIL = 0.15;
    private static final int MIN_DEFIZIT = 300;
    private static final int MAX_DEFIZIT = 500;
    
    //Zunehmen: Anteil der addiert wird (Richtwert 10 %):
    private static final double UEBERSCHUSS_ANTEIL = 0.10;
    private static final int MIN_UEBERSCHUSS = 200;
    private static final int MAX_UEBERSCHUSS = 400;

    //Untergrenze für Kalorienziel, damit Defizit gesund bleibt:
    private static final int MIN_ZIEL = 1200;
    

    public static void main(String[] args) {

        System.out.println("Hallo und Willkommen bei CalSip!");
        Scanner scanner = new Scanner(System.in);
        String d = "D";
        String k = "k";
        String a = "a";
        boolean abruch = false;
        while (!abruch) {

            System.out.println("Was möchten Sie tun?");
            System.out.println(1 + ". Wollen Sie Ihre Körperdaten ändern?");
            System.out.println("Dann geben Sie bitte D ein.");
            System.out.println();
            System.out.println(2 + ". Wollen Sie eingeben, was Sie gegessen haben, in Kalorien?");
            System.out.println("Dann geben Sie bitte K ein.");

            System.out.println();
            System.out.println(3 + ". Wollen Sie Ihr Ziel ändern (Halten, Abnehmen, Zunehmen)?");
            System.out.println("Dann geben Sie bitte Z ein.");

            System.out.println("Um das Programm zu beenden, geben Sie bitte A ein.");
            System.out.println("Was wollen Sie machen? Geben Sie bitte die dementsprechende Taste ein:");
            String taste = scanner.next();

            if (taste.equalsIgnoreCase(d)) {
                // Ruft die Methode auf, in der man die Körperdaten eingeben kann und die die
                // Kalorienanzahl berechnet, wie viele man essen darf, und beides speichert.
            }
            if (taste.equalsIgnoreCase(k)) {
                // Ruft die Methode auf, in der man die zu sich genommenen Kalorien eintragen
                // kann
                // und der noch freie Betrag zurückgegeben wird.
                nochFreieKalorien = kalorieneingabe();
                if (nochFreieKalorien <= 0) {
                    System.out.println("Achtung! Sie haben Ihre heutige Kalorienhöchstgrenze erreicht.");
                } else {
                    System.out.println("Sie dürfen noch " + nochFreieKalorien
                            + " Kalorien zu sich nehmen, bevor Sie Ihre heutige Höchstmenge erreichen.");
                }
            }

            if (taste.equalsIgnoreCase("z")) {
                zielModusWaehlen(scanner);
                System.out.println("Ihr Ziel wurde gespeichert: " + zielModus);
                //Erhaltungsbedarf feht noch...
            }

            if (taste.equalsIgnoreCase(a)) {
                abruch = true;
            }
        }
        System.out.print("CalSip wurde beendet. Wir wünschen noch einen schönen Tag und bleiben Sie gesund.");

        scanner.close();
    
    }

    public static int kalorieneingabe() {
        Scanner scanner = new Scanner(System.in);
        int zusichgenommeneKalorien = Integer.parseInt(scanner.next());// "Integer.parseInt()" wandelt den String in ein
                                                                       // int um.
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
         * Users zu
         * bekommen. Hier wird ein Objekt "scanner" erschaffen und die nächste
         * eingegebene Ganzzahl
         * dem Körpergewicht zugeschrieben.
         */

        double wasserbedarfInLitern = körpergewichtInKilogramm * 0.0325; // 0.0325 Liter pro Kilogramm ist ein Richtwert
                                                                         // von der "Techniker Krankenkasse"
        // Berechnung erfolg mit Double, da mit Kommazahlen gearbeitet wird.

        wasserbedarfInLitern = (int) (wasserbedarfInLitern * 100);
        wasserbedarfInLitern = wasserbedarfInLitern / 100;

        System.out.println("Der Wasserbedarf pro Tag (in Litern) beträgt für sie: " + wasserbedarfInLitern);
        //Wasserbedarf wird ausgegeben.
    }

    //lässt den Nutzer seinen Ziel-Modus wählen und speichert es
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
                return;
            } else if (eingabe.equals("2")) {
                zielModus = Ziel.ABNEHMEN;
                return;
            } else if (eingabe.equals("3")) {
                zielModus = Ziel.ZUNEHMEN;
                return;
            }
            System.out.println("Ungültige Eingabe. Bitte 1, 2 oder 3 eingeben.");
        }
    }

    //Berechnung des Erhaltungsbedarft mit gewähltem Ziel-Modus
    public static int berechneZielKalorien(int erhaltung) {
        if (zielModus == Ziel.ABNEHMEN) {
            int defizit = begrenzen((int) Math.round(erhaltung * DEFIZIT_ANTEIL),
                    MIN_DEFIZIT, MAX_DEFIZIT);
            return Math.max(erhaltung - defizit, MIN_ZIEL);
        }
        if (zielModus == Ziel.ZUNEHMEN) {
            int plus = begrenzen((int) Math.round(erhaltung * UEBERSCHUSS_ANTEIL),
                    MIN_UEBERSCHUSS, MAX_UEBERSCHUSS);
            return erhaltung + plus;
        }
        return erhaltung;
    }

    //begrenzt einen Wert auf den Bereich zwischen min und max:
    private static int begrenzen(int wert, int min, int max) {
        return Math.max(min, Math.min(max, wert));
    }
}
