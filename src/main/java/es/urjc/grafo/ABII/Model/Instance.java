package es.urjc.grafo.ABII.Model;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Representa una instancia del problema.
 * Contiene la matriz de tiempos de procesamiento de cada tótem en cada humano.
 * El archivo de instancia debe tener el siguiente formato:
 * - Primera línea: número de tótems y número de humanos.
 * - Siguientes líneas: para cada tótem, los tiempos de procesamiento de cada humano.
 */
public class Instance {
    private String name;
    private int numberOfTotems;
    private int numberOfHumans;
    private int[][] processingTimes; // processingTimes[totem][human]

    /**
     * Lee un archivo de instancia y parsea su contenido para el problema.
     * @param filePath Ruta al archivo de instancia.
     */
    public Instance(String filePath) {
        File file = new File(filePath);
        try {
            this.name = file.getName();
            Scanner scanner = new Scanner(file);
            // Read first line
            if (scanner.hasNextLine()) {
                String[] firstLine = scanner.nextLine().trim().split("\\s+");
                // For new problem: number of totems and number of humans
                numberOfTotems = Integer.parseInt(firstLine[0]);
                numberOfHumans = Integer.parseInt(firstLine[1]);
                processingTimes = new int[numberOfTotems][numberOfHumans];
            }
            // Read processing times for each totem
            int totemIdx = 0;
            while (scanner.hasNextLine() && totemIdx < numberOfTotems) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\s+");
                // Each line: for a totem, times for each human
                for (int h = 0; h < numberOfHumans; h++) {
                    processingTimes[totemIdx][h] = Integer.parseInt(parts[2 * h + 1]);
                }
                totemIdx++;
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Constructor alternativo para crear una instancia directamente desde una matriz de tiempos (para tests).
     * @param name Nombre de la instancia.
     * @param processingTimes Matriz [tótem][humano] de tiempos de procesamiento.
     */
    public Instance(String name, int[][] processingTimes) {
        this.name = name;
        this.numberOfTotems = processingTimes.length;
        this.numberOfHumans = processingTimes[0].length;
        this.processingTimes = processingTimes;
    }

    /**
     * Devuelve el nombre de la instancia (nombre del archivo).
     */
    public String getName() {
        return name;
    }

    /**
     * Devuelve el número de tótems.
     */
    public int getNumberOfTotems() {
        return numberOfTotems;
    }

    /**
     * Devuelve el número de humanos.
     */
    public int getNumberOfHumans() {
        return numberOfHumans;
    }

    /**
     * Devuelve el tiempo de procesamiento de un tótem en un humano.
     * @param totem Índice del tótem.
     * @param human Índice del humano.
     * @return Tiempo de procesamiento.
     */
    public int getProcessingTime(int totem, int human) {
        return processingTimes[totem][human];
    }

    /**
     * Devuelve la matriz de tiempos de procesamiento.
     * @return Matriz [tótem][humano] de tiempos.
     */
    public int[][] getProcessingTimes() {
        return processingTimes;
    }
}
