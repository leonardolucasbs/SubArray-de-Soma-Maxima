HISTÓRICO OBSOLETO — Material anterior à revisão. A análise, as medições e os gráficos vigentes estão no diretório do projeto, em relatorio/ e resultados/.

# Complexidade de Algoritmos — maxSub (Etapa 1: análise da v0)

Leonardo Lucas de Brito Silva – RGM: 38061805  
Lucca de Sena Barbosa – RGM: 383107238  
Cauã Augusto Machado de Negreiros – RGM: 38363194  
Turma 6 A · Noturno

## Código

```java
public static int maxSub(int[] v, int n) {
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
```

## Contagem de primitivas

*Pior caso: os dois if entram sempre. Laço aninhado multiplica: para cada volta do laço de fora, o de dentro roda inteiro, e o k roda no máximo n vezes (i = 0, j = n − 1).*

```
c1  -> v[0]           1
c2  -> melhor =       1
c3  -> i = 0          1
c4  -> i <            n + 1
c5  -> i++            n
c6  -> j = 0          n
c7  -> j <            n² + n
c8  -> j++            n²
c9  -> j >= i         n²
c10 -> soma = 0       n²
c11 -> k = i          n²
c12 -> k <=           n³ + n²
c13 -> k++            n³
c14 -> v[k]           n³
c15 -> soma +         n³
c16 -> soma =         n³
c17 -> soma > melhor  n²
c18 -> melhor =       n²
c19 -> return         1
```

## f(n)

f(n) = 1 + 1 + 1 + (n + 1) + n + n + (n² + n) + n² + n² + n² + n² + (n³ + n²) + n³ + n³ + n³ + n³ + n² + n² + 1

**Pior caso: f(n) = 5n³ + 8n² + 4n + 5**

**Melhor caso** (o `melhor = soma` nunca entra, sai o c18): f(n) = 5n³ + 7n² + 4n + 5

f(1.000) = 5.008.004.005 (pior) | 5.007.004.005 (melhor)

## c1·g(n) ≤ f(n) ≤ c2·g(n)

g(n) = n³    c1 = 5    c2 = 6

**Piso:** 5n³ + 8n² + 4n + 5 ≥ 5n³ equivale a 8n² + 4n + 5 ≥ 0. Vale para todo n ≥ 1.

**Teto:** 5n³ + 8n² + 4n + 5 ≤ 6n³ equivale a n³ ≥ 8n² + 4n + 5.

- n = 8: 512 ≥ 549? NÃO
- n = 9: 729 ≥ 689? SIM

Daí pra frente o n³ só dispara. n0 = 9.

## Tabela

| n | 5n³ (c1·g) | f(n) | 6n³ (c2·g) | fecha? |
|---|---|---|---|---|
| 1 | 5 | 22 | 6 | NÃO (vaza do teto) |
| 8 | 2.560 | 3.109 | 3.072 | NÃO (vaza do teto) |
| 9 | 3.645 | 4.334 | 4.374 | sim |
| 10 | 5.000 | 5.845 | 6.000 | sim |
| 20 | 40.000 | 43.285 | 48.000 | sim |

## Gráfico

![Gráfico](grafico.png)

## Conclusão

**5n³ ≤ f(n) ≤ 6n³ para todo n ≥ 9. O código é Θ(n³).**
