/**
 * Contador de primitivas de uma chamada instrumentada, em uma única thread.
 *
 * executadas: soma 1 a cada primitiva que de fato rodou.
 * folga: primitivas que a regra "no if, contem o pior caso" (seção 4 do enunciado)
 *        cobra, mas que não rodaram porque o if não entrou (ou rodou o ramo mais barato).
 *
 * executadas + folga é a contagem do pior caso e tem que bater com a f(n) da versão.
 */
public final class Contador {

    private static long executadas;
    private static long folga;

    private Contador() {
    }

    public static void zerar() {
        executadas = 0;
        folga = 0;
    }

    /** Soma primitivas que executaram. */
    public static void soma(int quantidade) {
        executadas += quantidade;
    }

    /** Conta a comparação (custa 1) e devolve o resultado dela. */
    public static boolean teste(boolean resultado) {
        executadas++;
        return resultado;
    }

    /** Registra o corpo de if que o pior caso conta, mas que não executou nesta entrada. */
    public static void folga(int quantidade) {
        folga += quantidade;
    }

    public static long executadas() {
        return executadas;
    }

    public static long folga() {
        return folga;
    }

    /** Contagem pelo pior caso dos ifs: o que rodou mais o que o pior caso cobraria. */
    public static long piorCaso() {
        return executadas + folga;
    }
}
