import java.util.Arrays;
import java.util.Random;

public class MaxSub {

    // v0: original (três laços, Θ(n³))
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

    // v1: j começa em i, o if (j >= i) sai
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

    // v2: soma acumulada, o laço do k sai (Θ(n²))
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

    // v3: primeiro elemento fora do laço, j começa em i + 1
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

    // v4: troca de estratégia 1 — prefixo e menor prefixo (Θ(n))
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

    // v5: troca de estratégia 2 — Kadane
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

    // v6: Kadane enxuto — começa em v[0], laço a partir de 1, sem o teste de zerar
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

    interface Versao { int rodar(int[] v, int n); }

    static final Versao[] VERSOES = { MaxSub::v1, MaxSub::v2, MaxSub::v3, MaxSub::v4, MaxSub::v5, MaxSub::v6 };

    static int falhas = 0;

    static void confere(int[] v, String nome) {
        int esperado = v0(v, v.length);
        for (int k = 0; k < VERSOES.length; k++) {
            int obtido = VERSOES[k].rodar(v.clone(), v.length);
            if (obtido != esperado) {
                falhas++;
                System.out.printf("FALHOU v%d em %s: %s -> %d (v0 = %d)%n",
                        k + 1, nome, Arrays.toString(v), obtido, esperado);
            }
        }
    }

    public static void main(String[] args) {
        // casos de borda
        confere(new int[]{7}, "1 elemento positivo");
        confere(new int[]{-7}, "1 elemento negativo");
        confere(new int[]{0}, "1 elemento zero");
        confere(new int[]{4, 4, 4, 4, 4}, "todos iguais positivos");
        confere(new int[]{-3, -3, -3, -3}, "todos iguais negativos");
        confere(new int[]{0, 0, 0}, "todos zero");
        confere(new int[]{1, 2, 3, 4, 5, 6}, "já ordenado");
        confere(new int[]{6, 5, 4, 3, 2, 1}, "ordem inversa");
        confere(new int[]{-1, -2, -3, -4}, "negativos decrescentes");
        confere(new int[]{-4, -3, -2, -1}, "negativos crescentes");
        confere(new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4}, "clássico");
        confere(new int[]{5, -100, 5}, "negativo no meio");
        confere(new int[]{-5, 10, -5}, "positivo cercado");

        // 1.000 entradas aleatórias
        Random r = new Random(2026);
        for (int t = 0; t < 1000; t++) {
            int n = 1 + r.nextInt(60);
            int[] v = new int[n];
            for (int i = 0; i < n; i++) v[i] = r.nextInt(201) - 100;
            confere(v, "aleatório " + t);
        }
        System.out.println(falhas == 0
                ? "OK: v1 a v6 deram a mesma saída da v0 em 13 casos de borda + 1000 aleatórios"
                : "Falhas: " + falhas);
    }
}
