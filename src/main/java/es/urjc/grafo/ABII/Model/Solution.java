package es.urjc.grafo.ABII.Model;

/**
 * Representa una solución para el problema.
 * La solución es una secuencia de tótems (índices), donde el orden en el array indica el orden de producción.
 * Por ejemplo, si hay 4 tótems, una solución posible sería:
 * [2, 0, 3, 1]
 * Esto indica que el primer tótem a producir es el 2, luego el 0, después el 3 y finalmente el 1.
 * El array debe ser una permutación de los índices de tótems (sin repeticiones ni omisiones).
 */
public record Solution(Integer[] solution) {
    /**
     * Devuelve la secuencia como un array de int (para compatibilidad con Evaluator).
     * @return Array de tótems en el orden de producción.
     */
    public int[] sequence() {
        int[] seq = new int[solution.length];
        for (int i = 0; i < solution.length; i++) {
            seq[i] = solution[i];
        }
        return seq;
    }
}
