import es.urjc.grafo.ABII.Model.Evaluator;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AlgorithmEvaluatorTest {
    @Test
    public void checkEvaluatorsTest() {
        // Matriz de tiempos del ejemplo del enunciado (5 tótems x 3 humanos)
        int[][] processingTimes = {
            {4, 6, 3}, // Tótem 0
            {2, 5, 4}, // Tótem 1
            {3, 2, 6}, // Tótem 2
            {5, 4, 3}, // Tótem 3
            {4, 3, 5}  // Tótem 4
        };
        // Instancia dummy para test
        Instance instance = new Instance("test", processingTimes);

        // Mapa de permutaciones esperadas y sus tiempos totales
        Map<List<Integer>, Integer> expectedQuality = new HashMap<>();
        expectedQuality.put(Arrays.asList(0, 1, 2, 3, 4), 33);
        expectedQuality.put(Arrays.asList(0, 1, 2, 4, 3), 33);
        expectedQuality.put(Arrays.asList(0, 1, 3, 2, 4), 33);
        expectedQuality.put(Arrays.asList(0, 1, 3, 4, 2), 33);
        expectedQuality.put(Arrays.asList(0, 1, 4, 2, 3), 33);
        expectedQuality.put(Arrays.asList(0, 2, 1, 3, 4), 31);
        expectedQuality.put(Arrays.asList(2, 1, 4, 0, 3), 26);
        expectedQuality.put(Arrays.asList(4, 3, 2, 1, 0), 29);

        for (Map.Entry<List<Integer>, Integer> entry : expectedQuality.entrySet()) {
            List<Integer> perm = entry.getKey();
            Integer[] permArr = perm.toArray(new Integer[0]);
            Solution sol = new Solution(permArr);
            int score = Evaluator.evaluate(sol, instance);
            Assertions.assertEquals(entry.getValue(), score, "Permutación: " + perm + " -> Esperado: " + entry.getValue() + ", Obtenido: " + score);
        }
    }
}
