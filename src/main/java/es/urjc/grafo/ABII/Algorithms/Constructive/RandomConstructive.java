package es.urjc.grafo.ABII.Algorithms.Constructive;

import java.util.Random;

/**
 * Constructivo aleatorio: una permutación aleatoria de los tótems (algoritmo con el que el
 * enunciado obtiene los valores de referencia).
 */
public class RandomConstructive {

    public static int[] construct(int n, Random random) {
        int[] seq = new int[n];
        for (int i = 0; i < n; i++) seq[i] = i;
        for (int i = n - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = seq[i];
            seq[i] = seq[j];
            seq[j] = t;
        }
        return seq;
    }
}
