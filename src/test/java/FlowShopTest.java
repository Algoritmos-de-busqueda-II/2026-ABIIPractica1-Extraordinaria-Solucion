import es.urjc.grafo.ABII.Algorithms.Constructive.NEH;
import es.urjc.grafo.ABII.Algorithms.Constructive.RandomConstructive;
import es.urjc.grafo.ABII.Model.Evaluator;
import es.urjc.grafo.ABII.Model.FlowShop;
import es.urjc.grafo.ABII.Model.Instance;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Random;

/**
 * Pruebas adicionales (no forman parte de la plantilla): comprueban la evaluación rápida
 * de {@link FlowShop} y la aceleración de Taillard frente a la evaluación directa.
 */
public class FlowShopTest {

    private static final String INSTANCE = "src/main/resources/instances/instancia14.txt";

    @Test
    public void makespanMatchesEvaluator() {
        Instance instance = new Instance(INSTANCE);
        FlowShop fs = new FlowShop(instance);
        Random random = new Random(3);
        for (int t = 0; t < 50; t++) {
            int[] seq = RandomConstructive.construct(instance.getNumberOfTotems(), random);
            Assertions.assertEquals(Evaluator.evaluate(FlowShop.toSolution(seq), instance), fs.makespan(seq));
        }
    }

    @Test
    public void taillardMatchesBruteForce() {
        Instance instance = new Instance(INSTANCE);
        FlowShop fs = new FlowShop(instance);
        int n = instance.getNumberOfTotems();
        Random random = new Random(4);
        for (int t = 0; t < 50; t++) {
            int[] perm = RandomConstructive.construct(n, random);
            int k = 1 + random.nextInt(n - 1);      // secuencia parcial perm[0..k-1]
            int job = perm[k];                       // tótem a insertar
            int[] seq = new int[n];
            System.arraycopy(perm, 0, seq, 0, k);
            int[] fast = fs.bestInsertion(seq, k, job);

            int bestBrute = Integer.MAX_VALUE;
            for (int pos = 0; pos <= k; pos++) {
                int[] tmp = new int[n];
                System.arraycopy(seq, 0, tmp, 0, k);
                FlowShop.insert(tmp, k, job, pos);
                bestBrute = Math.min(bestBrute, fs.makespan(tmp, k + 1));
            }
            Assertions.assertEquals(bestBrute, fast[1]);
            FlowShop.insert(seq, k, job, fast[0]);
            Assertions.assertEquals(fast[1], fs.makespan(seq, k + 1));
        }
    }

    @Test
    public void nehIsFeasible() {
        Instance instance = new Instance(INSTANCE);
        int[] seq = NEH.construct(new FlowShop(instance));
        Assertions.assertTrue(Evaluator.isFeasible(FlowShop.toSolution(seq), instance));
    }
}
