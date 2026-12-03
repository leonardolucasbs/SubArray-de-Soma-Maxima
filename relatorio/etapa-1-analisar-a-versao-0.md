# Etapa 1 — Análise da v0

**O que o algoritmo faz.** Devolve a maior soma de um trecho contíguo e não vazio v[i..j] do vetor, que tem positivos e negativos. Em `[-2, 3, -1, 4, -5]` a resposta é 6, a soma de `[3, -1, 4]`. Em `[-5, -2, -8]` a resposta é −2: como `melhor` começa em `v[0]`, a resposta é sempre a soma de algum trecho, mesmo quando todas são negativas.

## Código da versão 0

É o código do Anexo, Tema 6, do enunciado, escrito em Java (`int[] v` no lugar de `int v[]`). Nenhuma instrução foi alterada. Os números à esquerda são as linhas usadas na contagem.

```java
 1  public static int v0(int[] v, int n) {
 2      int melhor = v[0];
 3      for (int i = 0; i < n; i++) {
 4          for (int j = 0; j < n; j++) {
 5              if (j >= i) {
 6                  int soma = 0;
 7                  for (int k = i; k <= j; k++) {
 8                      soma = soma + v[k];
 9                  }
10                  if (soma > melhor) {
11                      melhor = soma;
12                  }
13              }
14          }
15      }
16      return melhor;
17  }
```

## Contagem linha por linha

Regras da seção 4 do enunciado: atribuição, operação aritmética, comparação, incremento e acesso a vetor custam 1 cada; o teste de um laço que dá t voltas roda t + 1 vezes; no `if`, conta-se o pior caso; `return` custa 1. As linhas com só `}` não têm primitivas.

Duas somas aparecem na conta:

- **P = n(n + 1)/2** é o número de pares (i, j) com j ≥ i. Para cada i, j vai de i até n − 1, ou seja, n − i valores: n + (n − 1) + … + 1 = n(n + 1)/2 (o laço triangular da seção 4).
- **S = n(n + 1)(n + 2)/6** é o total de voltas do laço do k. No par (i, j) o k dá j − i + 1 voltas. Fixando i e chamando m = n − i, essas voltas são 1 + 2 + … + m = m(m + 1)/2. Somando para m de 1 a n: S = ½[Σm² + Σm] = ½[n(n + 1)(2n + 1)/6 + n(n + 1)/2] = n(n + 1)(n + 2)/6.

| Linha | Código | Primitivas × vezes que rodam | Total da linha |
| --- | --- | --- | --- |
| 2 | `int melhor = v[0];` | acesso v[0] (1) + atribuição (1) | 2 |
| 3 | `for (int i = 0; i < n; i++)` | i = 0 (1) + teste i < n (n + 1) + i++ (n) | 2n + 2 |
| 4 | `for (int j = 0; j < n; j++)` | j = 0 (n) + teste j < n (n² + n) + j++ (n²) | 2n² + 2n |
| 5 | `if (j >= i)` | comparação (n²) | n² |
| 6 | `int soma = 0;` | atribuição (P) | P |
| 7 | `for (int k = i; k <= j; k++)` | k = i (P) + teste k <= j (S + P) + k++ (S) | 2S + 2P |
| 8 | `soma = soma + v[k];` | acesso v[k] + adição + atribuição, 3 primitivas (S) | 3S |
| 10 | `if (soma > melhor)` | comparação (P) | P |
| 11 | `melhor = soma;` | atribuição, pior caso: o if sempre entra (P) | P |
| 16 | `return melhor;` | return (1) | 1 |

**Por que as linhas 6 a 11 rodam P vezes e não n².** O `if (j >= i)` da linha 5 depende só dos índices: para qualquer vetor ele é verdadeiro em exatamente P dos n² pares. O pior caso dele já é o que sempre acontece. O `if (soma > melhor)` da linha 10 depende dos dados; pela regra da seção 4 contamos o pior caso, em que a linha 11 roda nas P comparações.

## f(n) do pior caso

Somando a última coluna:

f(n) = 2 + (2n + 2) + (2n² + 2n) + n² + P + (2S + 2P) + 3S + P + P + 1 = 5S + 5P + 3n² + 4n + 5

Substituindo P e S:

5S = (5n³ + 15n² + 10n)/6, 5P = (15n² + 15n)/6, 3n² = 18n²/6, 4n = 24n/6, 5 = 30/6

**f(n) = (5n³ + 48n² + 49n + 30)/6**

Em n = 1.000: P = 500.500, S = 167.167.000 e **f(1.000) = 841.341.505** primitivas.

## Melhor caso

O melhor caso é diferente: a linha 11 nunca roda. Isso acontece quando nenhuma soma supera `v[0]`, por exemplo num vetor de zeros ou em `[5, −1, −1]`. Tirando as P atribuições da linha 11:

**f_melhor(n) = f(n) − P = (5n³ + 45n² + 46n + 30)/6**, e f_melhor(1.000) = 840.841.005.

O pior caso como contado (linha 11 em todas as P comparações) é um teto que nenhuma entrada alcança exatamente: a primeira comparação é a do trecho [0, 0], cuja soma é o próprio `v[0]` e empata com `melhor`. A contagem real de qualquer entrada fica entre f_melhor(n) e f(n) − 1. As duas pontas são Θ(n³), então a classe não depende da entrada.

## Prova de que f(n) é Θ(n³)

Escolhemos **g(n) = n³, c₁ = 1/2, c₂ = 2 e n₀ = 8** e mostramos c₁·g(n) ≤ f(n) ≤ c₂·g(n) para todo n ≥ n₀.

- **Piso, c₁·g(n) ≤ f(n).** Multiplicando por 6: 3n³ ≤ 5n³ + 48n² + 49n + 30, ou seja, 2n³ + 48n² + 49n + 30 ≥ 0, que vale para todo n ≥ 1.
- **Teto, f(n) ≤ c₂·g(n).** Multiplicando por 6: 5n³ + 48n² + 49n + 30 ≤ 12n³, ou seja, 7n³ − 48n² − 49n − 30 ≥ 0. Para n ≥ 8 temos 7n − 48 ≥ 8 e 8n − 49 ≥ 15, logo 7n³ − 48n² − 49n − 30 = (7n − 48)n² − 49n − 30 ≥ 8n² − 49n − 30 = n(8n − 49) − 30 ≥ 8·15 − 30 = 90 > 0.

Em n = 7 o teto falha (740 > 686), então n₀ = 8 é o primeiro valor que serve com essas constantes. Logo **(1/2)n³ ≤ f(n) ≤ 2n³ para todo n ≥ 8, e a v0 é Θ(n³)**. O melhor caso também é Θ(n³), pelas mesmas constantes, porque f_melhor(n) também tem (5/6)n³ como termo dominante e os demais coeficientes positivos.

| n | c₁·g(n) = n³/2 | f(n) | c₂·g(n) = 2n³ | c₁·g(n) ≤ f(n) ≤ c₂·g(n)? |
| --- | --- | --- | --- | --- |
| 1 | 0,5 | 22 | 2 | não (f passa do teto) |
| 5 | 62,5 | 350 | 250 | não (f passa do teto) |
| 7 | 171,5 | 740 | 686 | não (f passa do teto) |
| **8** | **256** | **1.009** | **1.024** | **sim (n₀)** |
| 9 | 364,5 | 1.334 | 1.458 | sim |
| 20 | 4.000 | 10.035 | 16.000 | sim |
| 50 | 62.500 | 124.580 | 250.000 | sim |
| 1.000 | 500.000.000 | 841.341.505 | 2.000.000.000 | sim |

![As três curvas c₁·g(n), f(n) e c₂·g(n) da v0. A partir de n₀ = 8, f(n) fica entre as duas.](../resultados/etapa-1/grafico-theta-v0.png)
