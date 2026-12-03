import java.nio.file.Path;
import java.util.Arrays;

/**
 * Confere o contador de primitivas de cada versão contra o oráculo ContagemExata e contra a f(n),
 * e grava o resultado em resultados/etapa-3/teste-contador.txt.
 */
public final class TesteContador {
    private static int comparacoes;

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void conferir(int[] v, int n, long... manual) {
        long[] exatas = ContagemExata.porVersao(v, n);
        int esperado = Versoes.v0(v, n);
        for (Versao versao : Versao.values()) {
            Contador.zerar();
            int saida = versao.rodarContando(v, n);
            long obtido = Contador.executadas();
            int k = versao.ordinal();
            String caso = versao + " n=" + n + " " + Arrays.toString(v);
            exigir(saida == esperado && saida == versao.rodar(v, n), "Saída " + caso);
            exigir(obtido == exatas[k], "Contagem " + caso + " medida=" + obtido + " esperada=" + exatas[k]);
            if (manual.length > 0) {
                exigir(obtido == manual[k], "Traçado manual " + caso);
            }
            exigir(obtido <= versao.f(n), "Limite " + caso);
            exigir(Contador.folga() >= 0 && Contador.piorCaso() == versao.f(n),
                    "Pior caso " + caso + " executadas+folga=" + Contador.piorCaso() + " f(n)=" + versao.f(n));
            comparacoes++;
        }
    }

    private static void conferirLimite(Versao versao, int[] v) {
        Contador.zerar();
        versao.rodarContando(v);
        exigir(Contador.executadas() == versao.f(v.length) && Contador.folga() == 0, "Testemunha " + versao);
    }

    public static void main(String[] args) {
        Saida saida = new Saida(Path.of("resultados", "etapa-3", "teste-contador.txt"));
        conferir(new int[]{1}, 1, 21, 20, 16, 13, 9, 8, 7);
        conferir(new int[]{-1}, 1, 21, 20, 16, 13, 10, 9, 7);
        conferir(new int[]{0}, 1, 21, 20, 16, 13, 9, 8, 7);
        conferir(new int[]{1, 2}, 2, 58, 52, 34, 28, 19, 16, 15);
        conferir(new int[]{-2, -1}, 2, 58, 52, 34, 28, 21, 18, 14);
        int[][] dirigidos = {
            {1, 2, 3}, {3, 2, 1}, {0, 0, 0}, {-1, -2, -3}, {-3, -2, -1},
            {-2, 1, -3, 4, -1, 2}, {3, -3, 3, -3}, {-4, -2, 7, 1}
        };
        for (int[] v : dirigidos) {
            conferir(v, v.length);
        }
        conferir(new int[]{-2, -1, 100}, 2, 58, 52, 34, 28, 21, 18, 14);
        // Todas as combinações de quatro elementos em base 5.
        for (int codigo = 0; codigo < 625; codigo++) {
            int[] v = new int[4];
            int resto = codigo;
            for (int i = 0; i < v.length; i++) {
                v[i] = resto % 5 - 2;
                resto /= 5;
            }
            conferir(v, v.length);
        }
        long[] referencia = {841341505, 839342505, 3508505, 3505505, 10999, 9000, 7999};
        for (Versao versao : Versao.values()) {
            exigir(versao.f(1000) == referencia[versao.ordinal()], "f(1000) " + versao);
        }
        exigir(Custos.v0Melhor(1000) == 840841005, "Melhor caso");
        exigir(Custos.v0(2000) == 6698683005L, "Contagem acima de int");
        for (int n = 1; n <= 1000; n++) {
            long anterior = Long.MAX_VALUE;
            for (Versao versao : Versao.values()) {
                exigir(versao.f(n) < anterior, "Redução " + versao + " n=" + n);
                anterior = versao.f(n);
            }
        }
        for (int n : new int[]{1, 2, 10, 100, 300}) {
            int[] negativos = Entradas.negativoCrescente(n);
            conferirLimite(Versao.V4, negativos);
            conferirLimite(Versao.V5, negativos);
            conferirLimite(Versao.V6, Entradas.crescentePositivo(n));
        }
        saida.linha("OK: %d comparações versão/entrada de saída, contagem exata e limite.", comparacoes);
        saida.linha("OK: executadas + folga dos ifs = f(n) nas mesmas %d comparações.", comparacoes);
        saida.linha("Traçados manuais: três unitários, dois pares e um prefixo com sentinela.");
        saida.linha("Incluídos 625 vetores exaustivos de tamanho 4 e oito vetores dirigidos adicionais.");
        saida.linha("f(1000) de v0 a v6: %s", Arrays.toString(referencia));
        saida.linha("OK: melhor caso da v0, contagem em long, seis reduções para n de 1 a 1000.");
        saida.linha("OK: 15 igualdades com o limite, sem folga, nas testemunhas de v4, v5 e v6.");
        saida.gravar();
    }
}
