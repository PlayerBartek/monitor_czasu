import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

    private static LocalDateTime startCzas = null;
    private static final String PLIK = "sesje.txt";

     void main() {

        Scanner scanner = new Scanner(System.in);
        int wybor = 0;

         try {
             while (wybor != 4) {
                 System.out.println("\n=== MONITOR CZASU ===");
                 System.out.println("1. Rozpocznij nową sesję");
                 System.out.println("2. Zakończ sesję");
                 System.out.println("3. Pokaż historię sesji");
                 System.out.println("4. Wyjdź");
                 System.out.print("Wybierz opcję: ");

                 try {
                     wybor = Integer.parseInt(scanner.nextLine());

                     switch (wybor) {
                         case 1:
                             try {
                                 rozpocznijSesje();
                             } catch (IllegalStateException e) {
                                 System.out.println("Błąd: " + e.getMessage());
                             }
                             break;
                         case 2:
                             try {
                                 zakonczSesje();
                             } catch (IllegalStateException e) {
                                 System.out.println("Błąd: " + e.getMessage());
                             }
                             break;
                         case 3:
                             pokazHistorie();
                             break;
                         case 4:
                             System.out.println("Zamykanie programu...");
                             break;
                         default:
                             System.out.println("Niepoprawny wybór!");
                     }
                 } catch (NumberFormatException e) {
                     System.out.println("Błąd: wybierz numer od 1 do 4! \n");
                 }
             }
         } finally {
             System.out.println("Operacja zakończona.");
             scanner.close();
         }
     }

    private static void rozpocznijSesje() {
        if (startCzas != null) {
            throw new IllegalStateException("Sesja już trwa! Zakończ ją przed rozpoczęciem nowej.");
        }

        startCzas = LocalDateTime.now();
        System.out.println("Sesja rozpoczęta o: " + startCzas.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }

    private static void zakonczSesje() {
        if (startCzas == null) {
            throw new IllegalStateException("Nie rozpoczęto żadnej sesji!");
        }

        LocalDateTime koniec = LocalDateTime.now();
        long minuty = Duration.between(startCzas, koniec).toMinutes();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String linia = "[" + koniec.format(formatter) + "] Sesja trwała: " + minuty + " minut";

        //zapis do pliku
        try (FileWriter fw = new FileWriter(PLIK, true)) {
            fw.write(linia + System.lineSeparator());
            System.out.println("Sesja zakończona. Czas trwania: " + minuty + " minut");
        } catch (IOException e) {
            System.out.println("Błąd zapisu do pliku!");
        } finally {
            startCzas = null;
        }
    }


    private static void pokazHistorie() {
        File plik = new File(PLIK);
        //wczyt pliku
        if (!plik.exists()) {
            System.out.println("Brak zapisanych sesji.");
            try {
                plik.createNewFile();
            } catch (IOException e) {
                System.out.println("Nie można utworzyć pliku!");
            }
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(plik))) {
            String linia;
            System.out.println("\n=== HISTORIA SESJI ===");

            boolean pusty = true;
            while ((linia = br.readLine()) != null) {
                System.out.println(linia);
                pusty = false;
            }

            if (pusty) {
                System.out.println("Brak zapisanych sesji.");
            }

        } catch (IOException e) {
            System.out.println("Błąd odczytu pliku!");
        }
    }

