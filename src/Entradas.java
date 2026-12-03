import java.util.Random;

/** Gera os vetores de entrada (fora do cronômetro). */
public final class Entradas {

    private static final int VALOR_MINIMO = -100;
    private static final int VALOR_MAXIMO = 100;

    private Entradas() {
    }

    public static int[] aleatorio(int n, Random gerador) {
        int[] v = new int[n];
        for (int i = 0; i < n; i++) {
            v[i] = VALOR_MINIMO + gerador.nextInt(VALOR_MAXIMO - VALOR_MINIMO + 1);
        }
        return v;
    }

    /** Perfil de diagnóstico positivo. */
    public static int[] crescentePositivo(int n) {
        int[] v = new int[n];
        for (int i = 0; i < n; i++) {
            v[i] = i + 1;
        }
        return v;
    }
    /** Diagnóstico de v4 e v5. Use n cuja soma triangular caiba em int. */
    public static int[] negativoCrescente(int n) {
        int[] v = new int[n];
        for (int i = 0; i < n; i++) {
            v[i] = i - n;
        }
        return v;
    }
}
