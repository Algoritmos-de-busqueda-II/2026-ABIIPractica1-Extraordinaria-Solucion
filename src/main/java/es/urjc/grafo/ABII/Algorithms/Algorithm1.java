package es.urjc.grafo.ABII.Algorithms;

import es.urjc.grafo.ABII.Algorithms.Metaheuristics.IteratedGreedy;
import es.urjc.grafo.ABII.Model.FlowShop;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;

import java.util.Random;

/**
 * Algoritmo metaheurístico 1 (obligatorio): Iterated Greedy con NEH y búsqueda local de inserción (d = 4, factor de temperatura 0,4).
 * Ver {@link IteratedGreedy} para la descripción completa.
 */
public class Algorithm1 implements Algorithm {

    private final long seed;
    private final long timeLimitMillis;

    /** Configuración por defecto: semilla fija y límite de tiempo según el tamaño. */
    public Algorithm1() {
        this(20252026L, -1);
    }

    /**
     * @param seed            semilla del generador aleatorio
     * @param timeLimitMillis límite de tiempo por instancia en ms (negativo = valor por defecto)
     */
    public Algorithm1(long seed, long timeLimitMillis) {
        this.seed = seed;
        this.timeLimitMillis = timeLimitMillis;
    }

    public Solution run(Instance instance) {
        long millis = timeLimitMillis > 0 ? timeLimitMillis
                : TimeBudget.defaultMillis(instance.getNumberOfTotems(), instance.getNumberOfHumans());
        IteratedGreedy algorithm = new IteratedGreedy(4, 0.4, new Random(seed));
        return FlowShop.toSolution(algorithm.run(instance, TimeBudget.ofMillis(millis)));
    }

    public String toString() {
        return "IG";
    }
}
