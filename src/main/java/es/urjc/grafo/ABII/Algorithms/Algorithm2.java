package es.urjc.grafo.ABII.Algorithms;

import es.urjc.grafo.ABII.Algorithms.Metaheuristics.SimulatedAnnealing;
import es.urjc.grafo.ABII.Model.FlowShop;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;

import java.util.Random;

/**
 * Algoritmo metaheurístico 2 (opcional): recocido simulado con vecindario de inserción, enfriamiento geométrico por tiempo y recalentamientos (aceptación inicial 0,5; Tf = T0/1000; 5 ciclos).
 * Ver {@link SimulatedAnnealing} para la descripción completa.
 */
public class Algorithm2 implements Algorithm {

    private final long seed;
    private final long timeLimitMillis;

    /** Configuración por defecto: semilla fija y límite de tiempo según el tamaño. */
    public Algorithm2() {
        this(20252026L, -1);
    }

    /**
     * @param seed            semilla del generador aleatorio
     * @param timeLimitMillis límite de tiempo por instancia en ms (negativo = valor por defecto)
     */
    public Algorithm2(long seed, long timeLimitMillis) {
        this.seed = seed;
        this.timeLimitMillis = timeLimitMillis;
    }

    public Solution run(Instance instance) {
        long millis = timeLimitMillis > 0 ? timeLimitMillis
                : TimeBudget.defaultMillis(instance.getNumberOfTotems(), instance.getNumberOfHumans());
        SimulatedAnnealing algorithm = new SimulatedAnnealing(0.5, 0.001, 5, new Random(seed));
        return FlowShop.toSolution(algorithm.run(instance, TimeBudget.ofMillis(millis)));
    }

    public String toString() {
        return "SA";
    }
}
