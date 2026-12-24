package es.urjc.grafo.ABII.Algorithms.Metaheuristics;

import es.urjc.grafo.ABII.Algorithms.Constructive.NEH;
import es.urjc.grafo.ABII.Algorithms.LocalSearch.InsertionLocalSearch;
import es.urjc.grafo.ABII.Algorithms.TimeBudget;
import es.urjc.grafo.ABII.Model.FlowShop;
import es.urjc.grafo.ABII.Model.Instance;

import java.util.Random;

/**
 * Recocido simulado (<i>Simulated Annealing</i>) con vecindario de inserción.
 * <ul>
 *     <li><b>Solución inicial</b>: NEH.</li>
 *     <li><b>Vecino</b>: se extrae un tótem de una posición aleatoria y se inserta en otra
 *     posición aleatoria (movimiento <i>shift</i>); se evalúa en O(n · m).</li>
 *     <li><b>Aceptación</b>: criterio de Metropolis; un empeoramiento Δ se acepta con
 *     probabilidad exp(-Δ / T).</li>
 *     <li><b>Temperatura inicial</b>: se estima con una muestra de movimientos para que un
 *     empeoramiento medio se acepte con probabilidad {@code initialAcceptance}.</li>
 *     <li><b>Enfriamiento</b>: geométrico en función del tiempo consumido,
 *     {@code T(t) = T0 · (Tf / T0)^(t / tMax)}, con {@code Tf = T0 · finalRatio}; así el
 *     esquema se adapta automáticamente al límite de tiempo.</li>
 *     <li><b>Recalentamiento</b>: el tiempo se divide en {@code cycles} ciclos de enfriamiento;
 *     cada ciclo empieza desde la mejor solución conocida.</li>
 *     <li><b>Intensificación final</b>: búsqueda local de inserción sobre la mejor solución.</li>
 * </ul>
 */
public class SimulatedAnnealing {

    private final double initialAcceptance;
    private final double finalRatio;
    private final int cycles;
    private final Random random;

    public SimulatedAnnealing(double initialAcceptance, double finalRatio, int cycles, Random random) {
        this.initialAcceptance = initialAcceptance;
        this.finalRatio = finalRatio;
        this.cycles = cycles;
        this.random = random;
    }

    public int[] run(Instance instance, TimeBudget budget) {
        FlowShop fs = new FlowShop(instance);
        int n = fs.getNumberOfTotems();

        int[] current = NEH.construct(fs);
        int currentValue = fs.makespan(current);
        int[] best = current.clone();
        int bestValue = currentValue;
        if (n < 2) return best;

        double t0 = estimateInitialTemperature(fs, current, currentValue);
        double tf = t0 * finalRatio;
        int[] neighbor = new int[n];
        int lastCycle = 0;

        while (!budget.isOver()) {
            double fraction = budget.elapsedFraction() * cycles;
            double cycleFraction = fraction - Math.floor(fraction);
            int cycle = (int) Math.floor(fraction);
            double temperature = t0 * Math.pow(tf / t0, cycleFraction);

            // Movimiento shift aleatorio.
            System.arraycopy(current, 0, neighbor, 0, n);
            int from = random.nextInt(n);
            int to = random.nextInt(n - 1);
            int job = FlowShop.removeAt(neighbor, n, from);
            FlowShop.insert(neighbor, n - 1, job, to >= from ? to + 1 : to);
            int value = fs.makespan(neighbor);

            int delta = value - currentValue;
            if (delta <= 0 || random.nextDouble() < Math.exp(-delta / temperature)) {
                int[] tmp = current;
                current = neighbor;
                neighbor = tmp;
                currentValue = value;
                if (value < bestValue) {
                    bestValue = value;
                    System.arraycopy(current, 0, best, 0, n);
                }
            }
            // Al empezar un nuevo ciclo se recalienta partiendo de la mejor solución.
            if (cycle != lastCycle) {
                lastCycle = cycle;
                System.arraycopy(best, 0, current, 0, n);
                currentValue = bestValue;
            }
        }
        // Intensificación final.
        new InsertionLocalSearch(fs, random).improve(best, bestValue, null);
        return best;
    }

    /**
     * T0 tal que un empeoramiento medio (estimado con 100 movimientos aleatorios desde la
     * solución inicial) se acepte con probabilidad {@code initialAcceptance}.
     */
    private double estimateInitialTemperature(FlowShop fs, int[] seq, int value) {
        int n = seq.length;
        int[] tmp = new int[n];
        double sum = 0;
        int count = 0;
        for (int s = 0; s < 100; s++) {
            System.arraycopy(seq, 0, tmp, 0, n);
            int from = random.nextInt(n);
            int to = random.nextInt(n - 1);
            int job = FlowShop.removeAt(tmp, n, from);
            FlowShop.insert(tmp, n - 1, job, to >= from ? to + 1 : to);
            int delta = fs.makespan(tmp) - value;
            if (delta > 0) {
                sum += delta;
                count++;
            }
        }
        double meanDelta = count > 0 ? sum / count : 1.0;
        return -meanDelta / Math.log(initialAcceptance);
    }
}
