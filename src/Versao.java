import java.util.List;

/** Liga o nome de cada versão ao método dela e à sua f(n). */
public enum Versao {
    V0(Versoes::v0, VersoesContadas::v0, Custos::v0, Classe.CUBICA),
    V1(Versoes::v1, VersoesContadas::v1, Custos::v1, Classe.CUBICA),
    V2(Versoes::v2, VersoesContadas::v2, Custos::v2, Classe.QUADRATICA),
    V3(Versoes::v3, VersoesContadas::v3, Custos::v3, Classe.QUADRATICA),
    V4(Versoes::v4, VersoesContadas::v4, Custos::v4, Classe.LINEAR),
    V5(Versoes::v5, VersoesContadas::v5, Custos::v5, Classe.LINEAR),
    V6(Versoes::v6, VersoesContadas::v6, Custos::v6, Classe.LINEAR);

    public enum Classe { CUBICA, QUADRATICA, LINEAR }

    @FunctionalInterface
    public interface Algoritmo {
        int rodar(int[] v, int n);
    }

    @FunctionalInterface
    public interface Custo {
        long f(long n);
    }

    private final Algoritmo algoritmo;
    private final Algoritmo contado;
    private final Custo custo;
    private final Classe classe;

    Versao(Algoritmo algoritmo, Algoritmo contado, Custo custo, Classe classe) {
        this.algoritmo = algoritmo;
        this.contado = contado;
        this.custo = custo;
        this.classe = classe;
    }

    public int rodar(int[] v) {
        return rodar(v, v.length);
    }

    public int rodar(int[] v, int n) {
        return algoritmo.rodar(v, n);
    }

    public int rodarContando(int[] v) {
        return rodarContando(v, v.length);
    }

    public int rodarContando(int[] v, int n) {
        return contado.rodar(v, n);
    }

    public long f(long n) {
        return custo.f(n);
    }

    public Classe classe() {
        return classe;
    }

    public String rotulo() {
        return name().toLowerCase();
    }

    public static List<Versao> refatoracoes() {
        return List.of(V1, V2, V3, V4, V5, V6);
    }
}
