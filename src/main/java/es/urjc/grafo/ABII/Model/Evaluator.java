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
        // Se aplica la recurrencia del enunciado:
        //   C[i][0] = C[i-1][0] + p[i][0]                         (primer humano)
        //   C[i][j] = max(C[i-1][j], C[i][j-1]) + p[i][j]          (resto de humanos)
        // Basta con guardar una fila: completion[j] contiene C[i-1][j] antes de actualizarla
        // y C[i][j] después; completion[j-1] ya contiene C[i][j-1].
        int[] sequence = solution.sequence();
        int m = instance.getNumberOfHumans();
        int[] completion = new int[m];
        for (int totem : sequence) {
            completion[0] += instance.getProcessingTime(totem, 0);
            for (int j = 1; j < m; j++) {
                completion[j] = Math.max(completion[j], completion[j - 1])
                        + instance.getProcessingTime(totem, j);
            }
        }
        // Cmax: instante en que el último humano termina el último tótem.
        return m == 0 ? 0 : completion[m - 1];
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
