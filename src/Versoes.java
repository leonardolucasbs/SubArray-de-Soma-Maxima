/**
 * As sete versões do maxSub (maior soma de um subvetor não vazio).
 * Cada versão parte da anterior. Todas recebem o vetor e o tamanho n (n >= 1).
 */
public final class Versoes {

    private Versoes() {
    }

    /** v0: código original, três laços. */
    public static int v0(int[] v, int n) {
        int melhor = v[0];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (j >= i) {
                    int soma = 0;
                    for (int k = i; k <= j; k++) {
                        soma = soma + v[k];
                    }
                    if (soma > melhor) {
                        melhor = soma;
                    }
                }
            }
        }
        return melhor;
    }

    /** v1: o j começa em i e o if (j >= i) sai. */
    public static int v1(int[] v, int n) {
        int melhor = v[0];
        for (int i = 0; i < n; i++) {
            for (int j = i; j < n; j++) {
                int soma = 0;
                for (int k = i; k <= j; k++) {
                    soma = soma + v[k];
                }
                if (soma > melhor) {
                    melhor = soma;
                }
            }
        }
        return melhor;
    }

    /** v2: soma acumulada, o laço do k sai. */
    public static int v2(int[] v, int n) {
        int melhor = v[0];
        for (int i = 0; i < n; i++) {
            int soma = 0;
            for (int j = i; j < n; j++) {
                soma = soma + v[j];
                if (soma > melhor) {
                    melhor = soma;
                }
            }
        }
        return melhor;
    }

    /** v3: o primeiro elemento sai do laço e o j começa em i + 1. */
    public static int v3(int[] v, int n) {
        int melhor = v[0];
        for (int i = 0; i < n; i++) {
            int soma = v[i];
            if (soma > melhor) {
                melhor = soma;
            }
            for (int j = i + 1; j < n; j++) {
                soma = soma + v[j];
                if (soma > melhor) {
                    melhor = soma;
                }
            }
        }
        return melhor;
    }

    /** v4 (troca de estratégia 1): prefixo e menor prefixo, um laço só. */
    public static int v4(int[] v, int n) {
        int melhor = v[0];
        int prefixo = v[0];
        int menor = 0;
        if (prefixo < menor) {
            menor = prefixo;
        }
        for (int j = 1; j < n; j++) {
            prefixo = prefixo + v[j];
            if (prefixo - menor > melhor) {
                melhor = prefixo - menor;
            }
            if (prefixo < menor) {
                menor = prefixo;
            }
        }
        return melhor;
    }

    /** v5 (troca de estratégia 2): Kadane, zerando a soma quando fica negativa. */
    public static int v5(int[] v, int n) {
        int melhor = v[0];
        int atual = v[0];
        if (atual < 0) {
            atual = 0;
        }
        for (int i = 1; i < n; i++) {
            atual = atual + v[i];
            if (atual > melhor) {
                melhor = atual;
            }
            if (atual < 0) {
                atual = 0;
            }
        }
        return melhor;
    }

    /** v6: Kadane enxuto, a decisão de recomeçar vira um if/else só. */
    public static int v6(int[] v, int n) {
        int melhor = v[0];
        int atual = v[0];
        for (int i = 1; i < n; i++) {
            if (atual > 0) {
                atual = atual + v[i];
            } else {
                atual = v[i];
            }
            if (atual > melhor) {
                melhor = atual;
            }
        }
        return melhor;
    }
}
