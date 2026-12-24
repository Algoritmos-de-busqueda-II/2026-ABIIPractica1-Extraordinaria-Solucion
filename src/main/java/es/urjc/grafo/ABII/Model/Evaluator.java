package es.urjc.grafo.ABII.Model;

import java.util.HashSet;
import java.util.Set;

/**
 * Clase utilitaria para evaluar soluciones del problema.
 */
public class Evaluator {

    /**
     * Evalúa una solución para el problema.
     * La solución es una secuencia de tótems (índices), y la instancia contiene la matriz de tiempos de procesamiento.
     * @param solution La solución a evaluar (secuencia de tótems).
     * @param instance La instancia con los tiempos de procesamiento.
     * @return Valor de la función objetivo.
     */
    public static int evaluate(Solution solution, Instance instance) {
        // TODO: Implementar el cálculo de la función objetivo.
        throw new UnsupportedOperationException("Método no implementado aún.");
    }

    /**
     * Verifica si la solución válida
     * @param solution La solución a verificar.
     * @param instance La instancia.
     * @return true si la solución es factible, false en caso contrario.
     */
    public static boolean isFeasible(Solution solution, Instance instance) {
        int n = instance.getNumberOfTotems();
        int[] sequence = solution.sequence();
        if (sequence == null || sequence.length != n) return false;
        Set<Integer> seen = new HashSet<>();
        for (int t : sequence) {
            if (t < 0 || t >= n || !seen.add(t)) return false;
        }
        return true;
    }

}
