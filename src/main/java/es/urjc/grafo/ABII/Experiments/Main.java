package es.urjc.grafo.ABII.Experiments;

import es.urjc.grafo.ABII.Algorithms.Algorithm;
import es.urjc.grafo.ABII.Algorithms.Algorithm1;
import es.urjc.grafo.ABII.Algorithms.Algorithm2;
import es.urjc.grafo.ABII.Model.Evaluator;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;

/**
 * Experimentación: ejecuta los dos algoritmos sobre todas las instancias de una carpeta y
 * genera los ficheros que pide el enunciado.
 * <ul>
 *     <li>{@code <salida>/<Algoritmo>.csv}: fichero separado por ";" con la cabecera
 *     "Nombre;Apellidos;DNI;Metaheurística" y una línea por instancia con
 *     instancia;Cmax;tiempo(s);secuencia.</li>
 *     <li>{@code <salida>/resultados.md}: tabla comparativa en Markdown con el valor de
 *     referencia, el valor obtenido, la desviación y el tiempo de cada algoritmo.</li>
 * </ul>
 * Uso: {@code java -cp target/classes es.urjc.grafo.ABII.Experiments.Main [instancias] [salida]}
 */
public class Main {

    /**
     * Valores de referencia (los mismos que usan las pruebas de AlgorithmGeneralTest y el
     * fichero Comparacion-defensa.xlsx). Hay que igualarlos o mejorarlos (minimización).
     */
    private static final Map<String, Double> REFERENCE = Map.ofEntries(
            Map.entry("instancia2.txt", 7166.0),
            Map.entry("instancia5.txt", 7720.0),
            Map.entry("instancia6.txt", 8505.0),
            Map.entry("instancia12.txt", 1140.0),
            Map.entry("instancia14.txt", 1621.0),
            Map.entry("instancia17.txt", 2049.0),
            Map.entry("instancia18.txt", 2032.0),
            Map.entry("instancia21.txt", 2189.0),
            Map.entry("instancia22.txt", 2181.0),
            Map.entry("instancia26.txt", 3391.0),
            Map.entry("instancia27.txt", 3386.0),
            Map.entry("instancia29.txt", 5673.0));

    public static void main(String[] args) throws IOException {
        String instancesDir = args.length > 0 ? args[0] : "src/main/resources/instances";
        String outputDir = args.length > 1 ? args[1] : "results";
        new File(outputDir).mkdirs();

        File[] files = new File(instancesDir).listFiles((dir, name) -> name.endsWith(".txt"));
        if (files == null || files.length == 0) {
            System.err.println("No se han encontrado instancias en " + instancesDir);
            return;
        }
        Arrays.sort(files, Comparator.comparingInt(Main::numberInName).thenComparing(File::getName));

        Algorithm[] algorithms = {new Algorithm1(), new Algorithm2()};
        int[][] values = new int[algorithms.length][files.length];
        double[][] times = new double[algorithms.length][files.length];

        for (int a = 0; a < algorithms.length; a++) {
            Algorithm algorithm = algorithms[a];
            try (PrintWriter out = new PrintWriter(new File(outputDir, algorithm + ".csv"), StandardCharsets.UTF_8)) {
                out.println("Solución de referencia;Profesorado de Algoritmos de Búsqueda II;-;" + algorithm);
                for (int f = 0; f < files.length; f++) {
                    Instance instance = new Instance(files[f].getPath());
                    long start = System.nanoTime();
                    Solution solution = algorithm.run(instance);
                    double seconds = (System.nanoTime() - start) / 1e9;
                    if (!Evaluator.isFeasible(solution, instance)) {
                        throw new IllegalStateException(algorithm + " ha generado una solución no factible en "
                                + instance.getName());
                    }
                    int value = Evaluator.evaluate(solution, instance);
                    values[a][f] = value;
                    times[a][f] = seconds;
                    out.println(instance.getName() + ";" + value + ";"
                            + String.format(Locale.ROOT, "%.2f", seconds) + ";" + join(solution.solution()));
                    System.out.printf(Locale.ROOT, "%-4s %-16s %8d %8.2f s%n",
                            algorithm, instance.getName(), value, seconds);
                }
            }
        }

        try (PrintWriter md = new PrintWriter(new File(outputDir, "resultados.md"), StandardCharsets.UTF_8)) {
            StringBuilder header = new StringBuilder("| Instancia | Tótems | Humanos | Referencia |");
            StringBuilder sep = new StringBuilder("|---|---:|---:|---:|");
            for (Algorithm algorithm : algorithms) {
                header.append(" ").append(algorithm).append(" Cmax | Desv. (%) | Tiempo (s) |");
                sep.append("---:|---:|---:|");
            }
            md.println(header);
            md.println(sep);
            for (int f = 0; f < files.length; f++) {
                Instance instance = new Instance(files[f].getPath());
                Double ref = REFERENCE.get(instance.getName());
                StringBuilder row = new StringBuilder("| " + instance.getName() + " | "
                        + instance.getNumberOfTotems() + " | " + instance.getNumberOfHumans() + " | "
                        + (ref == null ? "-" : String.valueOf(ref.intValue())) + " |");
                for (int a = 0; a < algorithms.length; a++) {
                    String dev = ref == null ? "-"
                            : String.format(Locale.ROOT, "%+.2f", 100.0 * (values[a][f] - ref) / ref);
                    row.append(" ").append(values[a][f]).append(" | ").append(dev).append(" | ")
                            .append(String.format(Locale.ROOT, "%.2f", times[a][f])).append(" |");
                }
                md.println(row);
            }
        }
        System.out.println("Resultados escritos en " + new File(outputDir).getAbsolutePath());
    }

    private static int numberInName(File f) {
        String digits = f.getName().replaceAll("\\D+", "");
        return digits.isEmpty() ? Integer.MAX_VALUE : Integer.parseInt(digits);
    }

    private static String join(Integer[] sol) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sol.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(sol[i]);
        }
        return sb.toString();
    }
}
