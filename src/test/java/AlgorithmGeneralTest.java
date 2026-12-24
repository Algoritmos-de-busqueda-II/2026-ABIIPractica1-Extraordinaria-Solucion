import es.urjc.grafo.ABII.Algorithms.Algorithm;
import es.urjc.grafo.ABII.Model.Evaluator;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;
import org.junit.jupiter.api.Assertions;

import java.io.File;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class AlgorithmGeneralTest {

    private static Map<String, Double> expectedQuality = new HashMap<>();

    private static void fillMap(){
        expectedQuality.put("instancia2.txt", 7166.0);
        expectedQuality.put("instancia5.txt", 7720.0);
        expectedQuality.put("instancia6.txt", 8505.0);
        expectedQuality.put("instancia12.txt", 1140.0);
        expectedQuality.put("instancia14.txt", 1621.0);
        expectedQuality.put("instancia17.txt", 2049.0);
        expectedQuality.put("instancia18.txt", 2032.0);
        expectedQuality.put("instancia21.txt", 2189.0);
        expectedQuality.put("instancia22.txt", 2181.0);
        expectedQuality.put("instancia26.txt", 3391.0);
        expectedQuality.put("instancia27.txt", 3386.0);
        expectedQuality.put("instancia29.txt", 5673.0);
    }

    public static void generalTest(String instancePath, Algorithm algorithm, long maxTimePerInstance) {
        try {
            fillMap();
            File folder = new File(instancePath);
            long numberOfInstances = 0;
            Instant instant = Instant.now();
            File[] entries = folder.listFiles();
            if (entries != null) {
                for (File fileEntry : entries) {
                    // Only process regular files with .txt extension (case-insensitive)
                    if (!fileEntry.isFile()) {
                        continue;
                    }
                    String name = fileEntry.getName();
                    if (!name.toLowerCase().endsWith(".txt")) {
                        continue;
                    }

                    numberOfInstances++;
                    Instance instance = new Instance(instancePath + File.separator + fileEntry.getName());
                    Solution solution = algorithm.run(instance);
                    Assertions.assertTrue(Evaluator.isFeasible(solution, instance), "La solución no es factible");
                    double score = Evaluator.evaluate(solution, instance);
                    System.out.println("Para la instancia " + fileEntry.getName() +
                            ", la calidad de la solución generada por el algoritmo "
                            + algorithm.toString() + " es " + score);
                    Assertions.assertTrue(
                            score <= expectedQuality.getOrDefault(fileEntry.getName(), Double.MAX_VALUE),
                            "La calidad  de la solución es mayor que la esperada para la instancia "
                                    + fileEntry.getName() + ". Obtenida: " + score
                                    + ", esperada: " + expectedQuality.getOrDefault(fileEntry.getName(), Double.MAX_VALUE));
                }
            }
            Duration elapsedTime = Duration.between(instant, Instant.now());
            Assertions.assertTrue(elapsedTime.getSeconds() <= (maxTimePerInstance * numberOfInstances),
                    "El algoritmo ha tardado más de un minuto de media");
        }
        catch (UnsupportedOperationException e) {
            Assertions.fail(algorithm.toString() + " no está implementado");
        }
        catch (Exception e) {
            Assertions.fail("Error en la ejecución del algoritmo");
        }
    }
}
