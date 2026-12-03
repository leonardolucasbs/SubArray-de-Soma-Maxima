import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/** Etapa 3: compara a v1 até a v6 com a v0 e grava o resultado em resultados/etapa-3/teste-equivalencia.txt. */
public final class TesteEquivalencia {

    private static final int QUANTIDADE_ALEATORIOS = 1000;
    private static final int TAMANHO_MAXIMO = 60;
    private static final long SEMENTE = 2026L;

    private final Saida saida = new Saida(Path.of("resultados", "etapa-3", "teste-equivalencia.txt"));
    private int falhas = 0;
    private int casos = 0;

    public static void main(String[] args) {
        TesteEquivalencia teste = new TesteEquivalencia();
        teste.rodarCasosDeBorda();
        teste.rodarAleatorios();
        int anteriores = teste.casos;
        for (int n = 1; n <= 5; n++) {
            teste.enumerar(new int[n], 0);
        }
        teste.imprimirResultado(teste.casos - anteriores);
        int[] foraDoDominio = {Integer.MIN_VALUE, -1};
        teste.saida.linha("Diagnóstico separado, overflow em [MIN_VALUE, -1]. v0=%d, v4=%d, v5=%d, v6=%d",
                Versao.V0.rodar(foraDoDominio), Versao.V4.rodar(foraDoDominio),
                Versao.V5.rodar(foraDoDominio), Versao.V6.rodar(foraDoDominio));
        teste.saida.gravar();
        if (teste.falhas > 0) {
            System.exit(1);
        }
    }

    private void rodarCasosDeBorda() {
        for (Map.Entry<String, int[]> caso : casosDeBorda().entrySet()) {
            conferir(caso.getKey(), caso.getValue());
        }
    }

    private void rodarAleatorios() {
        Random gerador = new Random(SEMENTE);
        for (int t = 1; t <= QUANTIDADE_ALEATORIOS; t++) {
            int n = 1 + gerador.nextInt(TAMANHO_MAXIMO);
            conferir("aleatório " + t, Entradas.aleatorio(n, gerador));
        }
    }

    private void conferir(String nome, int[] v) {
        casos++;
        int esperado = Versao.V0.rodar(v);
        for (Versao versao : Versao.refatoracoes()) {
            int obtido = versao.rodar(v.clone());
            if (obtido != esperado) {
                falhas++;
                saida.linha("FALHOU %s em %s: %s -> %d (v0 = %d)",
                        versao.rotulo(), nome, Arrays.toString(v), obtido, esperado);
            }
        }
    }

    private void enumerar(int[] v, int i) {
        if (i == v.length) {
            conferir("exaustivo", v);
            return;
        }
        for (int x = -2; x <= 2; x++) {
            v[i] = x;
            enumerar(v, i + 1);
        }
    }

    private void imprimirResultado(int exaustivos) {
        if (falhas == 0) {
            saida.linha("OK: v1 a v6 deram a mesma saída da v0 em %d casos (%d dirigidos + %d aleatórios + %d exaustivos)",
                    casos, casosDeBorda().size(), QUANTIDADE_ALEATORIOS, exaustivos);
        } else {
            saida.linha("%d falhas em %d casos", falhas, casos);
        }
    }

    private static Map<String, int[]> casosDeBorda() {
        Map<String, int[]> casos = new LinkedHashMap<>();
        casos.put("1 elemento positivo", new int[]{7});
        casos.put("1 elemento negativo", new int[]{-7});
        casos.put("1 elemento zero", new int[]{0});
        casos.put("todos iguais positivos", new int[]{4, 4, 4, 4, 4});
        casos.put("todos iguais negativos", new int[]{-3, -3, -3, -3});
        casos.put("todos zero", new int[]{0, 0, 0});
        casos.put("já ordenado", new int[]{1, 2, 3, 4, 5, 6});
        casos.put("ordem inversa", new int[]{6, 5, 4, 3, 2, 1});
        casos.put("negativos decrescentes", new int[]{-1, -2, -3, -4});
        casos.put("negativos crescentes", new int[]{-4, -3, -2, -1});
        casos.put("clássico", new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4});
        casos.put("negativo grande no meio", new int[]{5, -100, 5});
        casos.put("positivo cercado", new int[]{-5, 10, -5});
        casos.put("2 elementos", new int[]{-1, 3});
        casos.put("máximo repetido", new int[]{4, -8, 4, -8, 4});
        casos.put("máximo no início", new int[]{6, 5, -20, 1});
        casos.put("máximo no meio", new int[]{-9, 6, 5, -9});
        casos.put("máximo no fim", new int[]{1, -20, 6, 5});
        casos.put("sinais alternados", new int[]{-1, 2, -3, 4, -5, 6});
        casos.put("vetor maior", Entradas.aleatorio(320, new Random(SEMENTE)));
        return casos;
    }
}
