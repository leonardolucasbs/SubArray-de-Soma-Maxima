/**
 * As mesmas versões de Versoes.java, com o contador de primitivas.
 * Cada Contador.soma(k) tem um comentário dizendo quais primitivas está contando.
 * Cada Contador.folga(k) fica no else de um if cujo corpo o pior caso conta (seção 4):
 * assim executadas + folga reproduz, linha por linha, a f(n) do relatório.
 * Fica separado para o contador não atrapalhar a medição de tempo.
 */
public final class VersoesContadas {

    private VersoesContadas() {
    }

    public static int v0(int[] v, int n) {
        Contador.soma(2);                                     // v[0], melhor =
        int melhor = v[0];
        Contador.soma(1);                                     // i = 0
        for (int i = 0; Contador.teste(i < n); i++, Contador.soma(1)) {     // i <, i++
            Contador.soma(1);                                 // j = 0
            for (int j = 0; Contador.teste(j < n); j++, Contador.soma(1)) { // j <, j++
                // j >= i depende só dos índices: entra em exatamente P pares para qualquer
                // vetor, então o pior caso dele já é o que executa (sem folga).
                if (Contador.teste(j >= i)) {
                    Contador.soma(2); // soma = 0 e k = i
                    int soma = 0;
                    for (int k = i; Contador.teste(k <= j); k++, Contador.soma(1)) {
                        Contador.soma(3); // acesso, adição e atribuição
                        soma = soma + v[k];
                    }
                    if (Contador.teste(soma > melhor)) {
                        Contador.soma(1);                     // melhor =
                        melhor = soma;
                    } else {
                        Contador.folga(1);                    // melhor = (pior caso)
                    }
                }
            }
        }
        Contador.soma(1);                                     // return
        return melhor;
    }

    public static int v1(int[] v, int n) {
        Contador.soma(2);                                     // v[0], melhor =
        int melhor = v[0];
        Contador.soma(1);                                     // i = 0
        for (int i = 0; Contador.teste(i < n); i++, Contador.soma(1)) {
            Contador.soma(1);                                 // j = i
            for (int j = i; Contador.teste(j < n); j++, Contador.soma(1)) {
                Contador.soma(2); // soma = 0 e k = i
                int soma = 0;
                for (int k = i; Contador.teste(k <= j); k++, Contador.soma(1)) {
                    Contador.soma(3); // acesso, adição e atribuição
                    soma = soma + v[k];
                }
                if (Contador.teste(soma > melhor)) {
                    Contador.soma(1);                         // melhor =
                    melhor = soma;
                } else {
                    Contador.folga(1);                        // melhor = (pior caso)
                }
            }
        }
        Contador.soma(1);                                     // return
        return melhor;
    }

    public static int v2(int[] v, int n) {
        Contador.soma(2);                                     // v[0], melhor =
        int melhor = v[0];
        Contador.soma(1);                                     // i = 0
        for (int i = 0; Contador.teste(i < n); i++, Contador.soma(1)) {
            Contador.soma(2);                                 // soma = 0, j = i
            int soma = 0;
            for (int j = i; Contador.teste(j < n); j++, Contador.soma(1)) {
                Contador.soma(3);                             // v[j], soma +, soma =
                soma = soma + v[j];
                if (Contador.teste(soma > melhor)) {
                    Contador.soma(1);                         // melhor =
                    melhor = soma;
                } else {
                    Contador.folga(1);                        // melhor = (pior caso)
                }
            }
        }
        Contador.soma(1);                                     // return
        return melhor;
    }

    public static int v3(int[] v, int n) {
        Contador.soma(2);                                     // v[0], melhor =
        int melhor = v[0];
        Contador.soma(1);                                     // i = 0
        for (int i = 0; Contador.teste(i < n); i++, Contador.soma(1)) {
            Contador.soma(2);                                 // v[i], soma =
            int soma = v[i];
            if (Contador.teste(soma > melhor)) {
                Contador.soma(1);                             // melhor =
                melhor = soma;
            } else {
                Contador.folga(1);                            // melhor = (pior caso)
            }
            Contador.soma(2);                                 // i + 1, j =
            for (int j = i + 1; Contador.teste(j < n); j++, Contador.soma(1)) {
                Contador.soma(3);                             // v[j], soma +, soma =
                soma = soma + v[j];
                if (Contador.teste(soma > melhor)) {
                    Contador.soma(1);                         // melhor =
                    melhor = soma;
                } else {
                    Contador.folga(1);                        // melhor = (pior caso)
                }
            }
        }
        Contador.soma(1);                                     // return
        return melhor;
    }

    public static int v4(int[] v, int n) {
        Contador.soma(2);                                     // v[0], melhor =
        int melhor = v[0];
        Contador.soma(2);                                     // v[0], prefixo =
        int prefixo = v[0];
        Contador.soma(1);                                     // menor = 0
        int menor = 0;
        if (Contador.teste(prefixo < menor)) {
            Contador.soma(1);                                 // menor =
            menor = prefixo;
        } else {
            Contador.folga(1);                                // menor = (pior caso)
        }
        Contador.soma(1);                                     // j = 1
        for (int j = 1; Contador.teste(j < n); j++, Contador.soma(1)) {
            Contador.soma(3);                                 // v[j], prefixo +, prefixo =
            prefixo = prefixo + v[j];
            Contador.soma(1);                                 // prefixo - menor
            if (Contador.teste(prefixo - menor > melhor)) {   // >
                Contador.soma(2);                             // prefixo - menor, melhor =
                melhor = prefixo - menor;
            } else {
                Contador.folga(2);                            // prefixo - menor, melhor = (pior caso)
            }
            if (Contador.teste(prefixo < menor)) {
                Contador.soma(1);                             // menor =
                menor = prefixo;
            } else {
                Contador.folga(1);                            // menor = (pior caso)
            }
        }
        Contador.soma(1);                                     // return
        return melhor;
    }

    public static int v5(int[] v, int n) {
        Contador.soma(2);                                     // v[0], melhor =
        int melhor = v[0];
        Contador.soma(2);                                     // v[0], atual =
        int atual = v[0];
        if (Contador.teste(atual < 0)) {
            Contador.soma(1);                                 // atual = 0
            atual = 0;
        } else {
            Contador.folga(1);                                // atual = 0 (pior caso)
        }
        Contador.soma(1);                                     // i = 1
        for (int i = 1; Contador.teste(i < n); i++, Contador.soma(1)) {
            Contador.soma(3);                                 // v[i], atual +, atual =
            atual = atual + v[i];
            if (Contador.teste(atual > melhor)) {
                Contador.soma(1);                             // melhor =
                melhor = atual;
            } else {
                Contador.folga(1);                            // melhor = (pior caso)
            }
            if (Contador.teste(atual < 0)) {
                Contador.soma(1);                             // atual = 0
                atual = 0;
            } else {
                Contador.folga(1);                            // atual = 0 (pior caso)
            }
        }
        Contador.soma(1);                                     // return
        return melhor;
    }

    public static int v6(int[] v, int n) {
        final int custoRamoIf = 3;                            // v[i], atual +, atual =
        final int custoRamoElse = 2;                          // v[i], atual =
        Contador.soma(2);                                     // v[0], melhor =
        int melhor = v[0];
        Contador.soma(2);                                     // v[0], atual =
        int atual = v[0];
        Contador.soma(1);                                     // i = 1
        for (int i = 1; Contador.teste(i < n); i++, Contador.soma(1)) {
            if (Contador.teste(atual > 0)) {
                Contador.soma(custoRamoIf);
                atual = atual + v[i];
            } else {
                Contador.soma(custoRamoElse);
                Contador.folga(custoRamoIf - custoRamoElse);  // pior ramo custa 1 a mais
                atual = v[i];
            }
            if (Contador.teste(atual > melhor)) {
                Contador.soma(1);                             // melhor =
                melhor = atual;
            } else {
                Contador.folga(1);                            // melhor = (pior caso)
            }
        }
        Contador.soma(1);                                     // return
        return melhor;
    }
}
