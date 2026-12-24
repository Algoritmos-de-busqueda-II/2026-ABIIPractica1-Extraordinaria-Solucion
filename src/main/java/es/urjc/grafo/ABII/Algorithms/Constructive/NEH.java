package es.urjc.grafo.ABII.Algorithms.Constructive;

import es.urjc.grafo.ABII.Model.FlowShop;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Heurística constructiva NEH (Nawaz, Enscore y Ham, 1983), la más conocida para el
 * flow shop de permutación.
 * <ol>
 *     <li>Se ordenan los tótems de mayor a menor tiempo total de proceso.</li>
 *     <li>Se van insertando uno a uno, en ese orden, en la posición de la secuencia parcial
 *     que da menor makespan (con la aceleración de Taillard, O(n^2 m) en total).</li>
 * </ol>
 */
public class NEH {

    /** Construye la secuencia NEH completa. */
    public static int[] construct(FlowShop fs) {
        int n = fs.getNumberOfTotems();
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt((Integer t) -> fs.totalProcessingTime(t)).reversed());
        int[] priority = new int[n];
        for (int i = 0; i < n; i++) priority[i] = order[i];
        return insertAll(fs, priority);
    }

    /**
     * Fase de inserción de NEH con un orden de prioridad dado: cada tótem se inserta en la
     * mejor posición de la secuencia parcial.
     */
    public static int[] insertAll(FlowShop fs, int[] priority) {
        int[] seq = new int[priority.length];
        int k = 0;
        for (int job : priority) {
            int[] best = fs.bestInsertion(seq, k, job);
            FlowShop.insert(seq, k, job, best[0]);
            k++;
        }
        return seq;
    }
}
