import java.io.IOException;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Etapa 4: contador de primitivas (bate com a f(n)?) e tempo de execução das sete versões.
 * Gera contador-primitivas.csv, tempos-todas-medicoes.csv, tempos-medianas.csv, ganho-total.csv
 * e maquina.txt em resultados/etapa-4/, ou na pasta passada como primeiro argumento
 * (usada no diagnóstico da Etapa 5, resultados/etapa-5-sem-cmov/).
 */
public final class Experimento {
    /** Oito tamanhos de 100 a 2.000 (faixa sugerida no anexo do tema 6) e três extras sem as cúbicas. */
    private static final int[] TAMANHOS = {100, 200, 400, 600, 800, 1000, 1500, 2000, 4000, 8000, 16000};
    private static final int MAIOR_N_CUBICAS = 2000;
    /** O contador roda nos tamanhos do cronômetro em que todas as versões rodam, mais três pequenos. */
    private static final int[] TAMANHOS_CONTADOR = {1, 2, 10, 100, 200, 400, 600, 800, 1000, 1500, 2000};
    private static final int REPETICOES = 15;
    private static final int AQUECIMENTO_LOCAL = 3;
    private static final int VISITAS_LOTE = 262144;
    private static final long SEMENTE = 2026L;
    private static Path pasta = Path.of("resultados", "etapa-4");

    // A leitura volátil mantém a entrada observável entre chamadas repetidas no lote.
    private static volatile int[] entradaDoLote;
    private static long sumidouro;

    public static void main(String[] args) throws IOException {
        if (args.length > 0) {
            pasta = Path.of(args[0]);
        }
        Files.createDirectories(pasta);
        registrarMaquina();
        Map<Integer, int[]> entradas = new TreeMap<>();
        for (int n : TAMANHOS) {
            entradas.put(n, aleatorio(n));
        }
        int bateram = 0;
        int linhas = 0;
        try (var csv = escritor("contador-primitivas.csv")) {
            csv.println("versao,entrada,n,executadas,folga_ifs,contador_pior_caso,f_n,bate_com_f,"
                    + "contagem_exata,executadas_igual_exata,executadas_igual_f");
            for (int n : TAMANHOS_CONTADOR) {
                int[][] perfis = {
                    entradas.computeIfAbsent(n, Experimento::aleatorio),
                    Entradas.crescentePositivo(n),
                    Entradas.negativoCrescente(n)
                };
                String[] nomes = {"aleatorio", "diagnostico_positivo", "diagnostico_negativo_crescente"};
                for (int p = 0; p < perfis.length; p++) {
                    bateram += registrarPerfil(csv, nomes[p], perfis[p]);
                    linhas += Versao.values().length;
                }
                System.out.println("Contador concluído em n = " + n);
            }
            if (csv.checkError()) throw new IOException("Falha ao gravar contador-primitivas.csv");
        }
        System.out.printf("Contador: executadas + folga = f(n) em %d de %d linhas%n", bateram, linhas);
        aquecerJvm();
        Map<Integer, Map<Versao, Double>> medianas = medir(entradas);
        registrarGanho(medianas);
        System.out.println("Soma de controle = " + sumidouro);
    }

    private static int[] aleatorio(int n) {
        return Entradas.aleatorio(n, new Random(SEMENTE + n));
    }

    private static PrintWriter escritor(String nome) throws IOException {
        return new PrintWriter(Files.newBufferedWriter(pasta.resolve(nome)));
    }

    private static void registrarMaquina() throws IOException {
        var so = (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        String cpu = System.getenv("MAXSUB_PROCESSADOR");
        String nucleos = System.getenv("MAXSUB_NUCLEOS_FISICOS");
        String modelo = System.getenv("MAXSUB_MODELO");
        Files.write(pasta.resolve("maquina.txt"), List.of(
                "Início da execução = " + ZonedDateTime.now(),
                "Sistema = " + so.getName() + " " + so.getVersion() + " (" + so.getArch() + ")",
                "Equipamento informado pelo sistema = " + (modelo == null ? "não coletado" : modelo),
                "Modelo do processador = " + (cpu == null ? "não coletado" : cpu),
                "Núcleos físicos = " + (nucleos == null ? "não coletado" : nucleos),
                "Processadores lógicos disponíveis à JVM = " + so.getAvailableProcessors(),
                "RAM física total visível ao sistema (bytes) = " + so.getTotalMemorySize(),
                "Java = " + System.getProperty("java.runtime.version") + " / " + System.getProperty("java.vendor"),
                "JVM = " + System.getProperty("java.vm.name") + " / " + System.getProperty("java.vm.version"),
                "Opções da JVM = " + ManagementFactory.getRuntimeMXBean().getInputArguments(),
                "Semente base = " + SEMENTE + ". Entrada de tempo: Random(base + n).",
                "Repetições por versão e tamanho = " + REPETICOES,
                "Ordem = rodadas externas; em cada rodada todos os tamanhos (ordem rotativa) e, em cada"
                        + " tamanho, todas as versões (ordem rotativa).",
                "Aquecimento global por versão em n=128 (cúbica/quadrática/linear) = "
                        + rodadas(Versao.V0) + "/" + rodadas(Versao.V2) + "/" + rodadas(Versao.V4),
                "Aquecimento local por versão e tamanho (lotes) = " + AQUECIMENTO_LOCAL,
                "Chamadas por lote linear = max(16, " + VISITAS_LOTE + " / n), divisão inteira. Demais = 1.",
                "Topologia informada pelo ambiente de execução. Virtualização não aferida."));
    }

    /** Roda as sete versões contadas numa entrada. Devolve quantas bateram com a f(n). */
    private static int registrarPerfil(PrintWriter csv, String perfil, int[] v) {
        long[] exatas = ContagemExata.porVersao(v, v.length);
        int bateram = 0;
        for (Versao versao : Versao.values()) {
            Contador.zerar();
            int saida = versao.rodarContando(v);
            long executadas = Contador.executadas();
            long folga = Contador.folga();
            long piorCaso = Contador.piorCaso();
            long exata = exatas[versao.ordinal()];
            long f = versao.f(v.length);
            csv.printf("%s,%s,%d,%d,%d,%d,%d,%b,%d,%b,%b%n", versao.rotulo(), perfil, v.length,
                    executadas, folga, piorCaso, f, piorCaso == f, exata, executadas == exata, executadas == f);
            if (saida != versao.rodar(v) || executadas != exata || piorCaso != f) {
                throw new AssertionError("Divergência em " + versao + ", " + perfil + ", n=" + v.length);
            }
            bateram++;
        }
        return bateram;
    }

    private static int rodadas(Versao versao) {
        return switch (versao.classe()) {
            case CUBICA -> 100;
            case QUADRATICA -> 1200;
            case LINEAR -> 16000;
        };
    }

    private static void aquecerJvm() {
        entradaDoLote = aleatorio(128);
        for (Versao versao : Versao.values()) {
            sumidouro += executarLote(versao, rodadas(versao));
        }
    }

    private static int chamadas(Versao versao, int n) {
        return versao.classe() == Versao.Classe.LINEAR ? Math.max(16, VISITAS_LOTE / n) : 1;
    }

    private static long executarLote(Versao versao, int chamadas) {
        long soma = 0;
        for (int i = 0; i < chamadas; i++) {
            soma += versao.rodar(entradaDoLote);
        }
        return soma;
    }

    private static List<Versao> versoesEm(int n) {
        return Arrays.stream(Versao.values())
                .filter(v -> n <= MAIOR_N_CUBICAS || v.classe() != Versao.Classe.CUBICA).toList();
    }

    /**
     * Cada rodada passa por todos os tamanhos e, em cada tamanho, por todas as versões.
     * Assim uma mudança de estado da máquina (frequência, núcleo, outro processo) atinge
     * todos os tamanhos e versões, em vez de virar um degrau num n específico.
     */
    private static Map<Integer, Map<Versao, Double>> medir(Map<Integer, int[]> entradas) throws IOException {
        Map<Integer, Map<Versao, double[]>> amostras = new TreeMap<>();
        for (int n : TAMANHOS) {
            entradaDoLote = entradas.get(n);
            Map<Versao, double[]> porVersao = new EnumMap<>(Versao.class);
            for (Versao v : versoesEm(n)) {
                porVersao.put(v, new double[REPETICOES]);
                for (int r = 0; r < AQUECIMENTO_LOCAL; r++) {
                    sumidouro += executarLote(v, chamadas(v, n));
                }
            }
            amostras.put(n, porVersao);
        }
        try (var bruto = escritor("tempos-todas-medicoes.csv")) {
            bruto.println("versao,n,repeticao,ordem,chamadas,tempo_lote_ns,ns_por_chamada");
            for (int r = 0; r < REPETICOES; r++) {
                for (int t = 0; t < TAMANHOS.length; t++) {
                    int n = TAMANHOS[(t + r) % TAMANHOS.length];
                    entradaDoLote = entradas.get(n);
                    List<Versao> versoes = versoesEm(n);
                    for (int i = 0; i < versoes.size(); i++) {
                        Versao v = versoes.get((r + i) % versoes.size());
                        int lote = chamadas(v, n);
                        long inicio = System.nanoTime();
                        long soma = executarLote(v, lote);
                        long ns = System.nanoTime() - inicio;
                        sumidouro += soma;
                        double porChamada = (double) ns / lote;
                        amostras.get(n).get(v)[r] = porChamada;
                        bruto.printf("%s,%d,%d,%d,%d,%d,%s%n", v.rotulo(), n, r + 1, i + 1, lote, ns, porChamada);
                    }
                }
                System.out.println("Rodada " + (r + 1) + " de " + REPETICOES + " concluída");
            }
            if (bruto.checkError()) throw new IOException("Falha ao gravar tempos-todas-medicoes.csv");
        }
        Map<Integer, Map<Versao, Double>> medianas = new TreeMap<>();
        try (var resumo = escritor("tempos-medianas.csv")) {
            resumo.println("versao,n,mediana_ns,f_n,ns_por_primitiva");
            for (var porTamanho : amostras.entrySet()) {
                int n = porTamanho.getKey();
                Map<Versao, Double> m = new EnumMap<>(Versao.class);
                for (var porVersao : porTamanho.getValue().entrySet()) {
                    Versao v = porVersao.getKey();
                    double[] tempos = porVersao.getValue().clone();
                    Arrays.sort(tempos);
                    double mediana = tempos[tempos.length / 2];
                    m.put(v, mediana);
                    resumo.printf("%s,%d,%s,%d,%s%n", v.rotulo(), n, mediana, v.f(n), mediana / v.f(n));
                }
                medianas.put(n, m);
            }
            if (resumo.checkError()) throw new IOException("Falha ao gravar tempos-medianas.csv");
        }
        return medianas;
    }

    private static void registrarGanho(Map<Integer, Map<Versao, Double>> medianas) throws IOException {
        List<Integer> comuns = new ArrayList<>();
        for (var e : medianas.entrySet()) {
            if (e.getValue().keySet().containsAll(List.of(Versao.V0, Versao.V6))) {
                comuns.add(e.getKey());
            }
        }
        int n = comuns.stream().mapToInt(Integer::intValue).max().orElseThrow();
        double ganho = medianas.get(n).get(Versao.V0) / medianas.get(n).get(Versao.V6);
        double razao = (double) Custos.v0(n) / Custos.v6(n);
        String linha = n + "," + ganho + "," + razao;
        Files.write(pasta.resolve("ganho-total.csv"), List.of("n,ganho_real,razao_teorica", linha));
        System.out.println("Maior n comum, ganho real e razão teórica = " + linha);
    }
}
