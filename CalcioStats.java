import java.io.*;
import java.nio.file.*;
import java.util.*;

public class CalcioStats {

    // Classe per rappresentare un giocatore
    static class Giocatore {
        String nome;
        String posizione;
        String squadra;
        int gol;
        int assist;
        int partite;
        int passaggiPrecisi;
        int tiriInPorta;
        int anni;

        // Costruttore
        Giocatore(String[] dati) {
            this.nome = dati[0];
            this.posizione = dati[1];
            this.squadra = dati[2];
            this.gol = Integer.parseInt(dati[3]);
            this.assist = Integer.parseInt(dati[4]);
            this.partite = Integer.parseInt(dati[5]);
            this.passaggiPrecisi = Integer.parseInt(dati[6]);
            this.tiriInPorta = Integer.parseInt(dati[7]);
            this.anni = Integer.parseInt(dati[8]);
        }

        // Calcola il punteggio totale (gol + assist)
        int getPunteggioTotale() {
            return gol + assist;
        }

        // Calcola la media gol per partita
        double getMediaGol() {
            return (double) gol / partite;
        }

        @Override
        public String toString() {
            return String.format("%-20s %-12s %-10s %2d gol %2d assist %2d anni",
                    nome, squadra, posizione, gol, assist, anni);
        }
    }

    public static void main(String[] args) {
        System.out.println("⚽ CALCIOSTATS - Analisi Giocatori Serie A ⚽");
        System.out.println("=".repeat(60));

        try {
            // Legge i dati dal file CSV
            List<Giocatore> giocatori = caricaGiocatori("data/giocatori.csv");

            if (giocatori.isEmpty()) {
                System.out.println("❌ Nessun giocatore caricato!");
                return;
            }

            // Menu interattivo
            Scanner scanner = new Scanner(System.in);
            int scelta;

            do {
                System.out.println("\n📊 COSA VUOI VEDERE?");
                System.out.println("1️⃣  Top 5 marcatori");
                System.out.println("2️⃣  Classifica assist");
                System.out.println("3️⃣  Giocatori con più partite");
                System.out.println("4️⃣  Squadre e i loro bomber");
                System.out.println("5️⃣  Statistiche complete (tabella)");
                System.out.println("6️⃣  Miglior media gol");
                System.out.println("7️⃣  Giocatori over 30");
                System.out.println("8️⃣  Grafico marcatori (ASCII)");
                System.out.println("0️⃣  Esci");
                System.out.print("\n👉 Scegli: ");

                scelta = scanner.nextInt();
                System.out.println();

                switch (scelta) {
                    case 1: topMarcatori(giocatori); break;
                    case 2: topAssist(giocatori); break;
                    case 3: piuPartite(giocatori); break;
                    case 4: squadreBomber(giocatori); break;
                    case 5: tabellaStatistiche(giocatori); break;
                    case 6: mediaGol(giocatori); break;
                    case 7: over30(giocatori); break;
                    case 8: graficoMarcatori(giocatori); break;
                    case 0: System.out.println("👋 Ciao!"); break;
                    default: System.out.println("❌ Scelta non valida");
                }

            } while (scelta != 0);

            scanner.close();

        } catch (Exception e) {
            System.out.println("❌ Errore: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Carica i giocatori dal file CSV
    static List<Giocatore> caricaGiocatori(String filePath) throws IOException {
        List<Giocatore> giocatori = new ArrayList<>();
        List<String> righe = Files.readAllLines(Paths.get(filePath));

        // Salta la prima riga (intestazione)
        for (int i = 1; i < righe.size(); i++) {
            String riga = righe.get(i);
            String[] dati = riga.split(",");
            giocatori.add(new Giocatore(dati));
        }

        System.out.println("✅ Caricati " + giocatori.size() + " giocatori\n");
        return giocatori;
    }

    // 1. Top 5 marcatori
    static void topMarcatori(List<Giocatore> giocatori) {
        System.out.println("⚽ TOP 5 MARCATORI:");
        System.out.println("-".repeat(40));

        giocatori.stream()
                .sorted((g1, g2) -> g2.gol - g1.gol)
                .limit(5)
                .forEach(g -> System.out.printf("%d. %s (%s) - %d gol\n",
                        giocatori.indexOf(g) + 1, g.nome, g.squadra, g.gol));
    }

    // 2. Top 5 assist
    static void topAssist(List<Giocatore> giocatori) {
        System.out.println("🎯 TOP 5 ASSIST:");
        System.out.println("-".repeat(40));

        giocatori.stream()
                .sorted((g1, g2) -> g2.assist - g1.assist)
                .limit(5)
                .forEach(g -> System.out.printf("%d. %s (%s) - %d assist\n",
                        giocatori.indexOf(g) + 1, g.nome, g.squadra, g.assist));
    }

    // 3. Più partite giocate
    static void piuPartite(List<Giocatore> giocatori) {
        System.out.println("🏃 GIOCATORI CON PIÙ PARTITE:");
        System.out.println("-".repeat(40));

        giocatori.stream()
                .sorted((g1, g2) -> g2.partite - g1.partite)
                .limit(5)
                .forEach(g -> System.out.printf("%d. %s (%s) - %d partite\n",
                        giocatori.indexOf(g) + 1, g.nome, g.squadra, g.partite));
    }

    // 4. Riassunto per squadra
    static void squadreBomber(List<Giocatore> giocatori) {
        System.out.println("🏆 SQUADRE E LORO BOMBER:");
        System.out.println("-".repeat(50));

        Map<String, Giocatore> bomberPerSquadra = new HashMap<>();

        // Trova il miglior marcatore per ogni squadra
        for (Giocatore g : giocatori) {
            if (!bomberPerSquadra.containsKey(g.squadra) ||
                    bomberPerSquadra.get(g.squadra).gol < g.gol) {
                bomberPerSquadra.put(g.squadra, g);
            }
        }

        // Stampa i risultati
        bomberPerSquadra.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().gol - e1.getValue().gol)
                .forEach(e -> System.out.printf("%-10s → %s (%d gol)\n",
                        e.getKey(), e.getValue().nome, e.getValue().gol));
    }

    // 5. Tabella statistiche complete
    static void tabellaStatistiche(List<Giocatore> giocatori) {
        System.out.println("📋 TABELLA COMPLETA GIOCATORI:");
        System.out.println("-".repeat(80));
        System.out.printf("%-20s %-10s %-10s %5s %5s %5s %5s %5s\n",
                "NOME", "SQUADRA", "RUOLO", "GOL", "ASS", "PREC", "TIRI", "ANNI");
        System.out.println("-".repeat(80));

        giocatori.stream()
                .sorted((g1, g2) -> g2.getPunteggioTotale() - g1.getPunteggioTotale())
                .forEach(g -> System.out.printf("%-20s %-10s %-10s %5d %5d %5d%% %5d %5d\n",
                        g.nome, g.squadra, g.posizione, g.gol, g.assist,
                        g.passaggiPrecisi, g.tiriInPorta, g.anni));
    }

    // 6. Miglior media gol
    static void mediaGol(List<Giocatore> giocatori) {
        System.out.println("📊 MIGLIOR MEDIA GOL:");
        System.out.println("-".repeat(40));

        giocatori.stream()
                .sorted((g1, g2) -> Double.compare(g2.getMediaGol(), g1.getMediaGol()))
                .limit(5)
                .forEach(g -> System.out.printf("%d. %s - %.2f gol/partita (%d gol in %d partite)\n",
                        giocatori.indexOf(g) + 1, g.nome, g.getMediaGol(), g.gol, g.partite));
    }

    // 7. Giocatori over 30//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        System.out.printf("Hello and welcome!");

        for (int i = 1; i <= 5; i++) {
            //TIP Press <shortcut actionId="Debug"/> to start debugging your code. We have set one <icon src="AllIcons.Debugger.Db_set_breakpoint"/> breakpoint
            // for you, but you can always add more by pressing <shortcut actionId="ToggleLineBreakpoint"/>.
            System.out.println("i = " + i);
        }
    }
}
    static void over30(List<Giocatore> giocatori) {
        System.out.println("👴 GIOCATORI OVER 30:");
        System.out.println("-".repeat(40));

        giocatori.stream()
                .filter(g -> g.anni >= 30)
                .sorted((g1, g2) -> g2.gol - g1.gol)
                .forEach(g -> System.out.printf("%s (%d anni) - %d gol\n",
                        g.nome, g.anni, g.gol));
    }

    // 8. Grafico ASCII dei marcatori
    static void graficoMarcatori(List<Giocatore> giocatori) {
        System.out.println("📈 GRAFICO MARCATORI:");
        System.out.println("-".repeat(40));

        // Trova il massimo gol per scalare il grafico
        int maxGol = giocatori.stream().mapToInt(g -> g.gol).max().orElse(1);

        giocatori.stream()
                .sorted((g1, g2) -> g2.gol - g1.gol)
                .limit(8)  // Top 8 per non affollare
                .forEach(g -> {
                    int barre = (int) ((double) g.gol / maxGol * 20);
                    System.out.printf("%-20s %2d gol │%s %d\n",
                            g.nome, g.gol, "█".repeat(barre), g.gol);
                });
    }
}