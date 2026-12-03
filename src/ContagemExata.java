import java.util.Arrays;

/** Oráculo para entradas pequenas. Reconstrói as somas por diferenças de prefixos em long. */
public final class ContagemExata {
    private ContagemExata() {
    }

    public static long[] porVersao(int[] v, int tamanho) {
        long[] prefixo = new long[tamanho + 1];
        long[] maiorPorFim = new long[tamanho];
        Arrays.fill(maiorPorFim, Long.MIN_VALUE);
        for (int i = 0; i < tamanho; i++) {
            prefixo[i + 1] = prefixo[i] + v[i];
        }

        long recordes = 0;
        long melhor = v[0];
        for (int inicio = 0; inicio < tamanho; inicio++) {
            for (int fim = inicio; fim < tamanho; fim++) {
                long soma = prefixo[fim + 1] - prefixo[inicio];
                maiorPorFim[fim] = Math.max(maiorPorFim[fim], soma);
                if (soma > melhor) {
                    melhor = soma;
                    recordes++;
                }
            }
        }

        // E[j] < 0 equivale a um novo mínimo de prefixo e a um corte na v5.
        long negativos = 0;
        long positivosAnteriores = 0;
        long recordesPorFim = 0;
        melhor = v[0];
        for (int j = 0; j < tamanho; j++) {
            if (maiorPorFim[j] < 0) {
                negativos++;
            }
            if (j > 0 && maiorPorFim[j - 1] > 0) {
                positivosAnteriores++;
            }
            if (maiorPorFim[j] > melhor) {
                melhor = maiorPorFim[j];
                recordesPorFim++;
            }
        }
        long n = tamanho;
        long p = Custos.pares(n);
        long q = Custos.paresSemDiagonal(n);
        long s = Custos.iteracoesK(n);
        return new long[] {
            5 + 4*n + 3*n*n + 4*p + 5*s + recordes,
            5 + 4*n + 6*p + 5*s + recordes,
            5 + 5*n + 6*p + recordes,
            5 + 8*n + 6*q + recordes,
            8*n + 1 + negativos + 2*recordesPorFim,
            7*n + 1 + negativos + recordesPorFim,
            6*n + 1 + positivosAnteriores + recordesPorFim
        };
    }
}
