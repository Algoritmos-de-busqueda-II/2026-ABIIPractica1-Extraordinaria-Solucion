package es.urjc.grafo.ABII.Algorithms.Metaheuristics;

import es.urjc.grafo.ABII.Algorithms.Constructive.NEH;
import es.urjc.grafo.ABII.Algorithms.LocalSearch.InsertionLocalSearch;
import es.urjc.grafo.ABII.Algorithms.TimeBudget;
import es.urjc.grafo.ABII.Model.FlowShop;
import es.urjc.grafo.ABII.Model.Instance;

import java.util.Random;

/**
 * Iterated Greedy (Ruiz y Stützle, 2007) para el flow shop de permutación.
 * <pre>
 *   s = NEH();  s = búsquedaLocal(s);  mejor = s
 *   mientras quede tiempo:
 *       s' = destrucción(s, d)          // se extraen d tótems al azar
 *       s' = reconstrucción(s', ...)    // se reinsertan uno a uno en su mejor posición (NEH)
 *       s' = búsquedaLocal(s')          // vecindario de inserción
 *       aceptación:  si Cmax(s') < Cmax(s) se acepta;
 *                    si no, se acepta con probabilidad exp(-(Cmax(s') - Cmax(s)) / T)
 *       actualizar mejor
 * </pre>
 * La temperatura es constante: {@code T = tempFactor · (suma de p) / (n · m · 10)}, como en el
 * artículo original (tempFactor = 0,4; d = 4).
 */
public class IteratedGreedy {

    private final int destructionSize;
    private final double tempFactor;
    private final Random random;

    public IteratedGreedy(int destructionSize, double tempFactor, Random random) {
        this.destructionSize = destructionSize;
        this.tempFactor = tempFactor;
        this.random = random;
    }

    public int[] run(Instance instance, TimeBudget budget) {
        FlowShop fs = new FlowShop(instance);
        int n = fs.getNumberOfTotems();
        int m = fs.getNumberOfHumans();
        InsertionLocalSearch localSearch = new InsertionLocalSearch(fs, random);

        long totalP = 0;
        for (int t = 0; t < n; t++) totalP += fs.totalProcessingTime(t);
        double temperature = tempFactor * totalP / (n * m * 10.0);

        int[] current = NEH.construct(fs);
        int currentValue = localSearch.improve(current, fs.makespan(current), budget);
        int[] best = current.clone();
        int bestValue = currentValue;

        int d = Math.min(destructionSize, Math.max(1, n - 1));
        int[] removed = new int[d];
        while (!budget.isOver()) {
            int[] candidate = current.clone();
            int k = n;
            // Destrucción: se eliminan d tótems aleatorios.
            for (int r = 0; r < d; r++) {
                int pos = random.nextInt(k);
                removed[r] = FlowShop.removeAt(candidate, k, pos);
                k--;
            }
            // Reconstrucción: cada tótem extraído se inserta en su mejor posición.
            int value = 0;
            for (int r = 0; r < d; r++) {
                int[] ins = fs.bestInsertion(candidate, k, removed[r]);
                FlowShop.insert(candidate, k, removed[r], ins[0]);
                k++;
                value = ins[1];
            }
            value = localSearch.improve(candidate, value, budget);

            // Criterio de aceptación tipo recocido simulado con temperatura constante.
            if (value < currentValue
                    || random.nextDouble() <= Math.exp(-(value - currentValue) / temperature)) {
                current = candidate;
                currentValue = value;
                if (value < bestValue) {
                    best = candidate.clone();
                    bestValue = value;
                }
            }
        }
        return best;
    }
}
