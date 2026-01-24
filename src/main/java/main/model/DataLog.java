package main.model;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class DataLog {

    private final FileWriter writer;

    public DataLog() throws IOException {
        File directory = new File("data");
        if (!directory.exists()) {
            boolean _ = directory.mkdirs();
        }

        // 2. Utworzenie pliku simulation.csv
        File file = new File(directory, "simulation.csv");

        // 3. Nagłówki
        try (FileWriter headerWriter = new FileWriter(file, false)) {
            headerWriter.write("Dzień;Żyjące zwierzęta;Żyjące rośliny;Wolne pola;Średnia energia zwierzaków;Średnio dzieci żyjących zwierzaków;Średnia długość życia martwych" + System.lineSeparator());
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        writer = new FileWriter(file, true); // false = nadpisz, true = dopisz
    }

    /**
     * Dopisuje nowy wiersz statystyk.
     */
    public void update(int day, int livingAnimals, int livingPlants, int vacantFields, double avgEnergy, double avgChildrenOfLiving, double avgDeceasedLifespan) {
        try {
            writer.write(
                    (day + ";" +
                            livingAnimals + ";" +
                            livingPlants + ";" +
                            vacantFields + ";" +
                            avgEnergy + ";" +
                            avgChildrenOfLiving + ";" +
                            avgDeceasedLifespan +
                            System.lineSeparator()
                                ).replace(".",",")
            );
            writer.flush();
        } catch (IOException e) {
            IO.println("[WARNING] Exception at csv file updating: " + e);
        }
    }

    /**
     * Zamknięcie pliku — wywołaj na koniec symulacji.
     */
    public void close() {
        try {
            writer.close();
        } catch (IOException e) {
            IO.println("[WARNING] Exception at csv file saving" + e);
        }
    }
}
