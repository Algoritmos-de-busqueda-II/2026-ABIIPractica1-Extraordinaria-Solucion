package es.urjc.grafo.ABII.Algorithms;

/**
 * Límite de tiempo de ejecución de un algoritmo.
 * <p>
 * Todos los algoritmos de este proyecto son de tipo "anytime": se detienen al agotar el
 * tiempo asignado y devuelven la mejor solución encontrada. El enunciado exige que el
 * tiempo medio no supere los 60 segundos por instancia; aquí se usa un presupuesto mucho
 * menor que crece con el tamaño de la instancia, como es habitual en la literatura del
 * flow shop (tiempo proporcional a n · m).
 */
public final class TimeBudget {

    private final long deadlineNanos;
    private final long startNanos;

    private TimeBudget(long millis) {
        this.startNanos = System.nanoTime();
        this.deadlineNanos = startNanos + millis * 1_000_000L;
    }

    /** Crea un presupuesto que empieza a contar en este momento. */
    public static TimeBudget ofMillis(long millis) {
        return new TimeBudget(millis);
    }

    /**
     * Presupuesto por defecto para una instancia con {@code n} tótems y {@code m} humanos:
     * 5 · n · m milisegundos, con un mínimo de 1 segundo.
     */
    public static long defaultMillis(int n, int m) {
        return Math.max(1_000L, 5L * n * m);
    }

    /** Indica si se ha agotado el tiempo. */
    public boolean isOver() {
        return System.nanoTime() >= deadlineNanos;
    }

    /** Fracción del tiempo consumida, en [0, 1]. */
    public double elapsedFraction() {
        double f = (double) (System.nanoTime() - startNanos) / (deadlineNanos - startNanos);
        return Math.min(1.0, Math.max(0.0, f));
    }
}
