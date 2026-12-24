package es.urjc.grafo.ABII.Model;

/**
 * Utilidades de evaluación rápida para el problema de secuenciación de tótems
 * (en la literatura, <i>Permutation Flow Shop Scheduling Problem</i>, PFSP, con objetivo Cmax).
 * <p>
 * Trabaja con secuencias {@code int[]} (más eficientes que {@link Solution}) e implementa la
 * <b>aceleración de Taillard (1990)</b>, que calcula el makespan resultante de insertar un tótem
 * en las k+1 posiciones posibles de una secuencia parcial de k tótems en O(k · m) en lugar de
 * O(k^2 · m). Es la pieza clave de NEH, de la búsqueda local por inserción y de Iterated Greedy.
 * <p>
 * Esta clase se ha añadido a la carpeta Model (permitido por el enunciado) sin modificar
 * ninguna de las clases originales. Una instancia de esta clase reserva sus matrices auxiliares
 * una sola vez, por lo que no debe compartirse entre hilos.
 */
public class FlowShop {

    private final int n;
    private final int m;
    private final int[][] p;      // p[tótem][humano]

    // Matrices auxiliares de Taillard: e = cabezas, q = colas, f = tiempos del tótem insertado.
    private final int[][] e;
    private final int[][] q;
    private final int[][] f;
    private final int[] row;

    public FlowShop(Instance instance) {
        this.n = instance.getNumberOfTotems();
        this.m = instance.getNumberOfHumans();
        this.p = instance.getProcessingTimes();
        this.e = new int[n + 1][m];
        this.q = new int[n + 2][m];
        this.f = new int[n + 1][m];
        this.row = new int[m];
    }

    public int getNumberOfTotems() {
        return n;
    }

    public int getNumberOfHumans() {
        return m;
    }

    public int getProcessingTime(int totem, int human) {
        return p[totem][human];
    }

    /** Suma de los tiempos de proceso de un tótem en todos los humanos. */
    public int totalProcessingTime(int totem) {
        int sum = 0;
        for (int h = 0; h < m; h++) sum += p[totem][h];
        return sum;
    }

    /**
     * Makespan de los {@code k} primeros tótems de {@code seq}, en O(k · m).
     */
    public int makespan(int[] seq, int k) {
        java.util.Arrays.fill(row, 0);
        for (int i = 0; i < k; i++) {
            int[] pt = p[seq[i]];
            row[0] += pt[0];
            for (int h = 1; h < m; h++) {
                row[h] = Math.max(row[h], row[h - 1]) + pt[h];
            }
        }
        return k == 0 ? 0 : row[m - 1];
    }

    /** Makespan de una secuencia completa. */
    public int makespan(int[] seq) {
        return makespan(seq, seq.length);
    }

    /**
     * Mejor posición para insertar {@code job} en la secuencia parcial {@code seq[0..k-1]}
     * (aceleración de Taillard).
     *
     * @return array {posición, makespan}; la posición está en [0, k]
     */
    public int[] bestInsertion(int[] seq, int k, int job) {
        // Cabezas: e[i][h] = fin del i-ésimo tótem de seq en el humano h.
        for (int i = 0; i < k; i++) {
            int[] pt = p[seq[i]];
            for (int h = 0; h < m; h++) {
                int prevJob = i > 0 ? e[i - 1][h] : 0;
                int prevMachine = h > 0 ? e[i][h - 1] : 0;
                e[i][h] = Math.max(prevJob, prevMachine) + pt[h];
            }
        }
        // Colas: q[i][h] = tiempo mínimo desde el inicio del tótem i en el humano h hasta el final.
        for (int h = 0; h < m; h++) q[k][h] = 0;
        for (int i = k - 1; i >= 0; i--) {
            int[] pt = p[seq[i]];
            for (int h = m - 1; h >= 0; h--) {
                int nextJob = q[i + 1][h];
                int nextMachine = h < m - 1 ? q[i][h + 1] : 0;
                q[i][h] = Math.max(nextJob, nextMachine) + pt[h];
            }
        }
        // f[pos][h] = fin de job en el humano h si se inserta en la posición pos.
        int[] pj = p[job];
        int bestPos = 0;
        int bestValue = Integer.MAX_VALUE;
        for (int pos = 0; pos <= k; pos++) {
            int value = 0;
            for (int h = 0; h < m; h++) {
                int prevJob = pos > 0 ? e[pos - 1][h] : 0;
                int prevMachine = h > 0 ? f[pos][h - 1] : 0;
                f[pos][h] = Math.max(prevJob, prevMachine) + pj[h];
                value = Math.max(value, f[pos][h] + q[pos][h]);
            }
            if (value < bestValue) {
                bestValue = value;
                bestPos = pos;
            }
        }
        return new int[]{bestPos, bestValue};
    }

    /** Inserta {@code job} en la posición {@code pos} de {@code seq[0..k-1]} (desplaza el resto). */
    public static void insert(int[] seq, int k, int job, int pos) {
        System.arraycopy(seq, pos, seq, pos + 1, k - pos);
        seq[pos] = job;
    }

    /** Elimina el tótem de la posición {@code pos} de {@code seq[0..k-1]} y lo devuelve. */
    public static int removeAt(int[] seq, int k, int pos) {
        int job = seq[pos];
        System.arraycopy(seq, pos + 1, seq, pos, k - pos - 1);
        return job;
    }

    /** Convierte una secuencia en la {@link Solution} de la plantilla. */
    public static Solution toSolution(int[] seq) {
        Integer[] sol = new Integer[seq.length];
        for (int i = 0; i < seq.length; i++) sol[i] = seq[i];
        return new Solution(sol);
    }
}
