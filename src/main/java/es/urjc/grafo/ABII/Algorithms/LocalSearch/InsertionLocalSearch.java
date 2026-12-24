package es.urjc.grafo.ABII.Algorithms.LocalSearch;

import es.urjc.grafo.ABII.Algorithms.Constructive.RandomConstructive;
import es.urjc.grafo.ABII.Algorithms.TimeBudget;
import es.urjc.grafo.ABII.Model.FlowShop;

import java.util.Random;

/**
 * Búsqueda local en el vecindario de inserción (Ruiz y Stützle, 2007).
 * <p>
 * Para cada tótem (en orden aleatorio) se extrae de la secuencia y se reinserta en la mejor
 * posición posible (aceleración de Taillard, O(n · m) por tótem). Si el makespan mejora se
 * acepta el cambio. El proceso se repite mientras alguna pasada completa produzca mejora.
 */
public class InsertionLocalSearch {

    private final FlowShop fs;
    private final Random random;

    public InsertionLocalSearch(FlowShop fs, Random random) {
        this.fs = fs;
        this.random = random;
    }

    /**
     * Mejora {@code seq} (se modifica) hasta un óptimo local.
     *
     * @param seq     secuencia completa
     * @param current makespan actual de {@code seq}
     * @param budget  límite de tiempo (puede ser {@code null})
     * @return makespan final
     */
    public int improve(int[] seq, int current, TimeBudget budget) {
        int n = seq.length;
        boolean improved = true;
        while (improved) {
            improved = false;
            int[] jobs = RandomConstructive.construct(n, random);
            for (int job : jobs) {
                int pos = indexOf(seq, job);
                FlowShop.removeAt(seq, n, pos);
                int[] best = fs.bestInsertion(seq, n - 1, job);
                if (best[1] < current) {
                    FlowShop.insert(seq, n - 1, job, best[0]);
                    current = best[1];
                    improved = true;
                } else {
                    FlowShop.insert(seq, n - 1, job, pos); // se deja como estaba
                }
                if (budget != null && budget.isOver()) {
                    return current;
                }
            }
        }
        return current;
    }

    private static int indexOf(int[] seq, int job) {
        for (int i = 0; i < seq.length; i++) {
            if (seq[i] == job) return i;
        }
        throw new IllegalArgumentException("El tótem " + job + " no está en la secuencia");
    }
}
