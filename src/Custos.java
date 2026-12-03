/** Limites didáticos para tamanhos de vetores Java (n >= 1). */
public final class Custos {

    private Custos() {
    }

    static long pares(long n) {
        return n * (n + 1) / 2;
    }

    static long paresSemDiagonal(long n) {
        return pares(n - 1);
    }

    static long iteracoesK(long n) {
        long p = pares(n);
        long terceiro = n + 2;
        // S = P(n) * (n + 2) / 3. Cancele o fator antes de multiplicar.
        if (terceiro % 3 == 0) {
            return Math.multiplyExact(p, terceiro / 3);
        }
        return Math.multiplyExact(p / 3, terceiro);
    }

    public static long v0Melhor(long n) {
        long k = Math.multiplyExact(5, iteracoesK(n));
        return Math.addExact(k, 4 * pares(n) + 3 * n * n + 4 * n + 5);
    }

    public static long v0(long n) {
        return Math.addExact(v0Melhor(n), pares(n));
    }

    public static long v1(long n) {
        long k = Math.multiplyExact(5, iteracoesK(n));
        return Math.addExact(k, 7 * pares(n) + 4 * n + 5);
    }

    public static long v2(long n) {
        return Math.addExact(Math.multiplyExact(7, pares(n)), 5 * n + 5);
    }

    public static long v3(long n) {
        return Math.addExact(Math.multiplyExact(7, paresSemDiagonal(n)), 9 * n + 5);
    }

    public static long v4(long n) {
        return 11 * n - 1;
    }

    public static long v5(long n) {
        return 9 * n;
    }

    public static long v6(long n) {
        return 8 * n - 1;
    }
}
