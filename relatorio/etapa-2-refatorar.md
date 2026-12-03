# Etapa 2 — Seis refatorações cumulativas

Cada versão parte da anterior: v0 → v1 → v2 → v3 → v4 → v5 → v6. Para cada uma mostramos o trecho antes e depois, o que mudou, por que o resultado continua o mesmo, a contagem linha por linha com as regras da seção 4, a nova f(n), quantas primitivas a menos ela faz em n = 1.000 e a prova da classe Θ com c₁, c₂ e n₀. As somas P e S são as da Etapa 1, e Q = n(n − 1)/2 = 0 + 1 + … + (n − 1).

## Tipo de cada refatoração (seção 3 do enunciado)

| Versão | O que muda | Tipo |
| --- | --- | --- |
| v1 | j começa em i e o `if (j >= i)` sai | melhoria do algoritmo (limite de laço, teste desnecessário) |
| v2 | a soma é acumulada e o laço do k sai | melhoria do algoritmo (variável local) |
| v3 | a primeira volta do j sai do laço | melhoria do algoritmo (trabalho desnecessário) |
| v4 | menor prefixo no lugar do laço do i | **troca de estratégia 1** (somas de prefixo) |
| v5 | algoritmo de Kadane | **troca de estratégia 2** (Kadane) |
| v6 | Kadane decide estender ou recomeçar num if/else só | melhoria do algoritmo (teste desnecessário) |

São quatro melhorias do próprio algoritmo e duas trocas de estratégia, o máximo permitido. As duas trocas estão justificadas nas seções da v4 e da v5. Todas as versões deram a mesma saída da v0 em todos os testes da Etapa 3.

## v1 — o j começa em i

**Antes · trecho da v0**

```java
for (int j = 0; j < n; j++) {
    if (j >= i) {
        int soma = 0;
        ...
    }
}
```

**Depois · v1**

```java
 1  public static int v1(int[] v, int n) {
 2      int melhor = v[0];
 3      for (int i = 0; i < n; i++) {
 4          for (int j = i; j < n; j++) {
 5              int soma = 0;
 6              for (int k = i; k <= j; k++) {
 7                  soma = soma + v[k];
 8              }
 9              if (soma > melhor) {
10                  melhor = soma;
11              }
12          }
13      }
14      return melhor;
15  }
```

**O que mudou.** O j passou a começar em i, e o `if (j >= i)` saiu.

**Por que o resultado continua o mesmo.** Na v0, quando j < i o `if` dava falso e a volta não fazia nada. Começando o j em i, só essas voltas vazias deixam de existir. Os pares (i, j) com j ≥ i continuam sendo visitados na mesma ordem, com as mesmas somas e as mesmas comparações com `melhor`.

**Contagem linha por linha.** O laço do j agora é triangular: dá n − i voltas para cada i, P no total.

| Linha | Código | Primitivas × vezes que rodam | Total da linha |
| --- | --- | --- | --- |
| 2 | `int melhor = v[0];` | acesso + atribuição (1) | 2 |
| 3 | `for (int i = 0; i < n; i++)` | i = 0 (1) + i < n (n + 1) + i++ (n) | 2n + 2 |
| 4 | `for (int j = i; j < n; j++)` | j = i (n) + j < n (P + n) + j++ (P) | 2P + 2n |
| 5 | `int soma = 0;` | atribuição (P) | P |
| 6 | `for (int k = i; k <= j; k++)` | k = i (P) + k <= j (S + P) + k++ (S) | 2S + 2P |
| 7 | `soma = soma + v[k];` | acesso + adição + atribuição (S) | 3S |
| 9 | `if (soma > melhor)` | comparação (P) | P |
| 10 | `melhor = soma;` | atribuição, pior caso (P) | P |
| 14 | `return melhor;` | return (1) | 1 |

**Nova f(n).** f(n) = 5S + 7P + 4n + 5 = **(5n³ + 36n² + 55n + 30)/6**.

**Diferença para a v0.** f_v0(n) − f_v1(n) = 3n² − 2P = n(2n − 1), positiva para todo n ≥ 1. Em n = 1.000: f(1.000) = 839.342.505, **1.999.000 primitivas a menos**.

**Classe Θ(n³).** g(n) = n³, c₁ = 1/2, c₂ = 2, n₀ = 7. O piso vale para n ≥ 1, porque f tem (5/6)n³ e os outros termos são positivos. Para o teto, 6(2n³ − f(n)) = 7n³ − 36n² − 55n − 30 = (7n − 36)n² − 55n − 30; para n ≥ 7, isso é ≥ 13n² − 55n − 30 = n(13n − 55) − 30 ≥ 7·36 − 30 > 0. A classe não mudou: o laço do k, que domina a conta, continua igual.

| n | c₁·g(n) | f(n) | c₂·g(n) | vale? |
| --- | --- | --- | --- | --- |
| 6 | 108 | 456 | 432 | não |
| **7** | **171,5** | **649** | **686** | **sim (n₀)** |
| 10 | 500 | 1.530 | 2.000 | sim |
| 1.000 | 500.000.000 | 839.342.505 | 2.000.000.000 | sim |

## v2 — a soma é acumulada e o laço do k sai

**Antes · trecho da v1**

```java
for (int j = i; j < n; j++) {
    int soma = 0;
    for (int k = i; k <= j; k++) {
        soma = soma + v[k];
    }
    if (soma > melhor) { melhor = soma; }
}
```

**Depois · v2**

```java
 1  public static int v2(int[] v, int n) {
 2      int melhor = v[0];
 3      for (int i = 0; i < n; i++) {
 4          int soma = 0;
 5          for (int j = i; j < n; j++) {
 6              soma = soma + v[j];
 7              if (soma > melhor) {
 8                  melhor = soma;
 9              }
10          }
11      }
12      return melhor;
13  }
```

**O que mudou.** O laço do k saiu. A variável `soma` passou a ser criada antes do laço do j e vai acumulando.

**Por que o resultado continua o mesmo.** A soma de v[i..j] é a soma de v[i..j − 1] mais v[j]. A v1 recalculava essa soma do zero a cada j; a v2 aproveita a da volta anterior. Começando em 0, depois de somar v[j] a variável `soma` vale exatamente o que a v1 calculava com o laço do k. As somas comparadas com `melhor` são as mesmas, na mesma ordem.

**Contagem linha por linha.**

| Linha | Código | Primitivas × vezes que rodam | Total da linha |
| --- | --- | --- | --- |
| 2 | `int melhor = v[0];` | acesso + atribuição (1) | 2 |
| 3 | `for (int i = 0; i < n; i++)` | i = 0 (1) + i < n (n + 1) + i++ (n) | 2n + 2 |
| 4 | `int soma = 0;` | atribuição (n) | n |
| 5 | `for (int j = i; j < n; j++)` | j = i (n) + j < n (P + n) + j++ (P) | 2P + 2n |
| 6 | `soma = soma + v[j];` | acesso + adição + atribuição (P) | 3P |
| 7 | `if (soma > melhor)` | comparação (P) | P |
| 8 | `melhor = soma;` | atribuição, pior caso (P) | P |
| 12 | `return melhor;` | return (1) | 1 |

**Nova f(n).** f(n) = 7P + 5n + 5 = **(7n² + 17n + 10)/2**.

**Diferença para a v1.** f_v1(n) − f_v2(n) = 5S − n ≥ 4n > 0. Em n = 1.000: f(1.000) = 3.508.505, **835.834.000 primitivas a menos**.

**Classe Θ(n²) — mudou de classe.** g(n) = n², c₁ = 7/2, c₂ = 9/2, n₀ = 10. Piso: (7/2)n² ≤ (7n² + 17n + 10)/2 equivale a 17n + 10 ≥ 0. Teto: (7n² + 17n + 10)/2 ≤ (9/2)n² equivale a n(2n − 17) ≥ 10, e para n ≥ 10 o lado esquerdo vale pelo menos 10·3 = 30.

| n | c₁·g(n) | f(n) | c₂·g(n) | vale? |
| --- | --- | --- | --- | --- |
| 9 | 283,5 | 365 | 364,5 | não |
| **10** | **350** | **440** | **450** | **sim (n₀)** |
| 1.000 | 3.500.000 | 3.508.505 | 4.500.000 | sim |

## v3 — a primeira volta do j sai do laço

**Antes · trecho da v2**

```java
int soma = 0;
for (int j = i; j < n; j++) {
    soma = soma + v[j];
    if (soma > melhor) { melhor = soma; }
}
```

**Depois · v3**

```java
 1  public static int v3(int[] v, int n) {
 2      int melhor = v[0];
 3      for (int i = 0; i < n; i++) {
 4          int soma = v[i];
 5          if (soma > melhor) {
 6              melhor = soma;
 7          }
 8          for (int j = i + 1; j < n; j++) {
 9              soma = soma + v[j];
10              if (soma > melhor) {
11                  melhor = soma;
12              }
13          }
14      }
15      return melhor;
16  }
```

**O que mudou.** A primeira volta do j (j = i) fazia `soma = 0 + v[i]`. Agora a soma já começa em `v[i]`, essa primeira comparação acontece antes do laço, e o j começa em i + 1.

**Por que o resultado continua o mesmo.** A primeira volta continua acontecendo, só que fora do laço: a soma `v[i]` é comparada com `melhor` do mesmo jeito. Depois o laço continua de j = i + 1 com a mesma soma acumulada. Saem o `soma = 0` e a soma com zero; os valores comparados e a ordem são os mesmos.

**Contagem linha por linha.** O laço do j vai de i + 1 até n − 1: n − 1 − i voltas para cada i, Q = n(n − 1)/2 no total.

| Linha | Código | Primitivas × vezes que rodam | Total da linha |
| --- | --- | --- | --- |
| 2 | `int melhor = v[0];` | acesso + atribuição (1) | 2 |
| 3 | `for (int i = 0; i < n; i++)` | i = 0 (1) + i < n (n + 1) + i++ (n) | 2n + 2 |
| 4 | `int soma = v[i];` | acesso + atribuição (n) | 2n |
| 5 | `if (soma > melhor)` | comparação (n) | n |
| 6 | `melhor = soma;` | atribuição, pior caso (n) | n |
| 8 | `for (int j = i + 1; j < n; j++)` | i + 1 e j = (n) + j < n (Q + n) + j++ (Q) | 2Q + 3n |
| 9 | `soma = soma + v[j];` | acesso + adição + atribuição (Q) | 3Q |
| 10 | `if (soma > melhor)` | comparação (Q) | Q |
| 11 | `melhor = soma;` | atribuição, pior caso (Q) | Q |
| 15 | `return melhor;` | return (1) | 1 |

**Nova f(n).** f(n) = 7Q + 9n + 5 = **(7n² + 11n + 10)/2**.

**Diferença para a v2.** f_v2(n) − f_v3(n) = 3n. Em n = 1.000: f(1.000) = 3.505.505, **3.000 primitivas a menos**. Só mudou o termo linear.

**Classe Θ(n²).** g(n) = n², c₁ = 7/2, c₂ = 9/2, n₀ = 7. Piso: 11n + 10 ≥ 0. Teto: equivale a n(2n − 11) ≥ 10, e para n ≥ 7 o lado esquerdo vale pelo menos 7·3 = 21.

| n | c₁·g(n) | f(n) | c₂·g(n) | vale? |
| --- | --- | --- | --- | --- |
| 6 | 126 | 164 | 162 | não |
| **7** | **171,5** | **215** | **220,5** | **sim (n₀)** |
| 10 | 350 | 410 | 450 | sim |
| 1.000 | 3.500.000 | 3.505.505 | 4.500.000 | sim |

## v4 — menor prefixo (troca de estratégia 1)

**Antes · v3:** os dois laços, do i (começo) e do j (fim).

**Depois · v4**

```java
 1  public static int v4(int[] v, int n) {
 2      int melhor = v[0];
 3      int prefixo = v[0];
 4      int menor = 0;
 5      if (prefixo < menor) {
 6          menor = prefixo;
 7      }
 8      for (int j = 1; j < n; j++) {
 9          prefixo = prefixo + v[j];
10          if (prefixo - menor > melhor) {
11              melhor = prefixo - menor;
12          }
13          if (prefixo < menor) {
14              menor = prefixo;
15          }
16      }
17      return melhor;
18  }
```

**O que mudou.** O laço do i saiu. Um laço só passa pelo vetor guardando a soma até a posição atual (`prefixo`) e o menor prefixo já visto (`menor`).

**Por que o resultado continua o mesmo.** Seja U[t] a soma dos t primeiros elementos, com U[0] = 0. A soma de v[i..j] é U[j + 1] − U[i]. Para um fim j fixo, a maior soma vem do menor U[i] com i ≤ j, que é o que `menor` guarda. Dentro do laço, `prefixo` vale U[j + 1] e `menor` vale o mínimo de U[0..j]; a comparação acontece **antes** de atualizar `menor`, então o trecho nunca fica vazio. O fim j = 0 é o candidato `v[0]`, que já é o valor inicial de `melhor`. Como a resposta é o máximo, sobre todos os fins j, da melhor soma terminada em j, o resultado é o mesmo da v3.

**Justificativa da troca.** Na v3, para cada fim j o algoritmo testava todos os começos i, o que é quadrático. Com o menor prefixo, o melhor começo para cada fim já está guardado, e o laço do i deixa de existir. É uma troca de estratégia (somas de prefixo), a primeira das duas permitidas, e é ela que leva o algoritmo a Θ(n).

**Contagem linha por linha.** O laço do j dá n − 1 voltas.

| Linha | Código | Primitivas × vezes que rodam | Total da linha |
| --- | --- | --- | --- |
| 2 | `int melhor = v[0];` | acesso + atribuição (1) | 2 |
| 3 | `int prefixo = v[0];` | acesso + atribuição (1) | 2 |
| 4 | `int menor = 0;` | atribuição (1) | 1 |
| 5 | `if (prefixo < menor)` | comparação (1) | 1 |
| 6 | `menor = prefixo;` | atribuição, pior caso (1) | 1 |
| 8 | `for (int j = 1; j < n; j++)` | j = 1 (1) + j < n (n) + j++ (n − 1) | 2n |
| 9 | `prefixo = prefixo + v[j];` | acesso + adição + atribuição (n − 1) | 3(n − 1) |
| 10 | `if (prefixo - menor > melhor)` | subtração + comparação (n − 1) | 2(n − 1) |
| 11 | `melhor = prefixo - menor;` | subtração + atribuição, pior caso (n − 1) | 2(n − 1) |
| 13 | `if (prefixo < menor)` | comparação (n − 1) | n − 1 |
| 14 | `menor = prefixo;` | atribuição, pior caso (n − 1) | n − 1 |
| 17 | `return melhor;` | return (1) | 1 |

**Nova f(n).** f(n) = 8 + 2n + 9(n − 1) = **11n − 1**.

**Diferença para a v3.** f_v3(n) − f_v4(n) = (7n² − 11n + 12)/2, positiva para todo n (o discriminante 121 − 336 é negativo). Em n = 1.000: f(1.000) = 10.999, **3.494.506 primitivas a menos**.

**Classe Θ(n) — mudou de classe.** g(n) = n, c₁ = 10, c₂ = 11, n₀ = 1: 10n ≤ 11n − 1 equivale a n ≥ 1, e 11n − 1 ≤ 11n sempre.

| n | c₁·g(n) | f(n) | c₂·g(n) | vale? |
| --- | --- | --- | --- | --- |
| **1** | **10** | **10** | **11** | **sim (n₀)** |
| 10 | 100 | 109 | 110 | sim |
| 1.000 | 10.000 | 10.999 | 11.000 | sim |

## v5 — Kadane (troca de estratégia 2)

**Antes · trecho da v4**

```java
int prefixo = v[0];
int menor = 0;
if (prefixo < menor) { menor = prefixo; }
for (int j = 1; j < n; j++) {
    prefixo = prefixo + v[j];
    if (prefixo - menor > melhor) { melhor = prefixo - menor; }
    if (prefixo < menor) { menor = prefixo; }
}
```

**Depois · v5**

```java
 1  public static int v5(int[] v, int n) {
 2      int melhor = v[0];
 3      int atual = v[0];
 4      if (atual < 0) {
 5          atual = 0;
 6      }
 7      for (int i = 1; i < n; i++) {
 8          atual = atual + v[i];
 9          if (atual > melhor) {
10              melhor = atual;
11          }
12          if (atual < 0) {
13              atual = 0;
14          }
15      }
16      return melhor;
17  }
```

**O que mudou.** No lugar de `prefixo` e `menor`, uma variável só, `atual`. A subtração `prefixo - menor`, feita duas vezes por volta no pior caso, saiu.

**Por que o resultado continua o mesmo.** Seja E[i] a maior soma de um trecho que termina em i. Pela v4, E[i] = U[i + 1] − min(U[0..i]), e vale a recorrência de Kadane E[i] = v[i] + max(0, E[i − 1]). Logo depois de `atual = atual + v[i]`, `atual` vale E[i], o mesmo candidato `prefixo − menor` que a v4 comparava com `melhor`. Depois do `if (atual < 0)`, `atual` guarda max(0, E[i]), a parte que vale a pena levar para o próximo elemento. Quando a v4 encontraria um prefixo menor (a soma ficou negativa), a v5 zera. Num vetor só de negativos, a comparação com `melhor` acontece antes de zerar, então o maior elemento continua sendo guardado.

**Justificativa da troca.** É o algoritmo de Kadane, citado na seção 3 como troca de estratégia, a segunda das duas permitidas. A v4 guardava dois valores e subtraía; o Kadane guarda só a melhor soma terminada na posição atual. A classe continua Θ(n), mas a constante cai de 11 para 9.

**Contagem linha por linha.**

| Linha | Código | Primitivas × vezes que rodam | Total da linha |
| --- | --- | --- | --- |
| 2 | `int melhor = v[0];` | acesso + atribuição (1) | 2 |
| 3 | `int atual = v[0];` | acesso + atribuição (1) | 2 |
| 4 | `if (atual < 0)` | comparação (1) | 1 |
| 5 | `atual = 0;` | atribuição, pior caso (1) | 1 |
| 7 | `for (int i = 1; i < n; i++)` | i = 1 (1) + i < n (n) + i++ (n − 1) | 2n |
| 8 | `atual = atual + v[i];` | acesso + adição + atribuição (n − 1) | 3(n − 1) |
| 9 | `if (atual > melhor)` | comparação (n − 1) | n − 1 |
| 10 | `melhor = atual;` | atribuição, pior caso (n − 1) | n − 1 |
| 12 | `if (atual < 0)` | comparação (n − 1) | n − 1 |
| 13 | `atual = 0;` | atribuição, pior caso (n − 1) | n − 1 |
| 16 | `return melhor;` | return (1) | 1 |

**Nova f(n).** f(n) = 7 + 2n + 7(n − 1) = **9n**.

**Diferença para a v4.** f_v4(n) − f_v5(n) = 2n − 1. Em n = 1.000: f(1.000) = 9.000, **1.999 primitivas a menos**.

**Classe Θ(n).** g(n) = n, c₁ = 9, c₂ = 10, n₀ = 1: 9n ≤ 9n ≤ 10n.

| n | c₁·g(n) | f(n) | c₂·g(n) | vale? |
| --- | --- | --- | --- | --- |
| **1** | **9** | **9** | **10** | **sim (n₀)** |
| 10 | 90 | 90 | 100 | sim |
| 1.000 | 9.000 | 9.000 | 10.000 | sim |

## v6 — Kadane decide antes da soma

**Antes · trecho da v5**

```java
int atual = v[0];
if (atual < 0) { atual = 0; }
for (int i = 1; i < n; i++) {
    atual = atual + v[i];
    if (atual > melhor) { melhor = atual; }
    if (atual < 0) { atual = 0; }
}
```

**Depois · v6**

```java
 1  public static int v6(int[] v, int n) {
 2      int melhor = v[0];
 3      int atual = v[0];
 4      for (int i = 1; i < n; i++) {
 5          if (atual > 0) {
 6              atual = atual + v[i];
 7          } else {
 8              atual = v[i];
 9          }
10          if (atual > melhor) {
11              melhor = atual;
12          }
13      }
14      return melhor;
15  }
```

**O que mudou.** Os dois `if (atual < 0) atual = 0` saíram (o de antes do laço e o de dentro). A decisão de continuar o trecho ou recomeçar virou um if/else só, antes da soma.

**Por que o resultado continua o mesmo.** Na v5, quando a soma que vinha não é positiva, ela vira 0 e depois recebe `0 + v[i]`, que é o mesmo que `atual = v[i]`. A v6 faz isso direto: se E[i − 1] > 0, E[i] = E[i − 1] + v[i]; senão, E[i] = v[i]. Quando `atual` é 0 as duas escolhas dão o mesmo valor. O `melhor` é comparado com o mesmo E[i] nas duas versões, inclusive quando todos os elementos são negativos.

**Contagem linha por linha.** No if/else, o pior caso é o ramo mais caro: a linha 6 (3 primitivas) contra a linha 8 (2 primitivas).

| Linha | Código | Primitivas × vezes que rodam | Total da linha |
| --- | --- | --- | --- |
| 2 | `int melhor = v[0];` | acesso + atribuição (1) | 2 |
| 3 | `int atual = v[0];` | acesso + atribuição (1) | 2 |
| 4 | `for (int i = 1; i < n; i++)` | i = 1 (1) + i < n (n) + i++ (n − 1) | 2n |
| 5 | `if (atual > 0)` | comparação (n − 1) | n − 1 |
| 6 ou 8 | `atual = atual + v[i];` ou `atual = v[i];` | pior ramo: acesso + adição + atribuição (n − 1) | 3(n − 1) |
| 10 | `if (atual > melhor)` | comparação (n − 1) | n − 1 |
| 11 | `melhor = atual;` | atribuição, pior caso (n − 1) | n − 1 |
| 14 | `return melhor;` | return (1) | 1 |

**Nova f(n).** f(n) = 5 + 2n + 6(n − 1) = **8n − 1**.

**Diferença para a v5.** f_v5(n) − f_v6(n) = n + 1. Em n = 1.000: f(1.000) = 7.999, **1.001 primitivas a menos**.

**Classe Θ(n).** g(n) = n, c₁ = 7, c₂ = 8, n₀ = 1: 7n ≤ 8n − 1 equivale a n ≥ 1, e 8n − 1 ≤ 8n sempre.

| n | c₁·g(n) | f(n) | c₂·g(n) | vale? |
| --- | --- | --- | --- | --- |
| **1** | **7** | **7** | **8** | **sim (n₀)** |
| 10 | 70 | 79 | 80 | sim |
| 1.000 | 7.000 | 7.999 | 8.000 | sim |

## Tabela de evolução

| Versão | O que mudou | f(n) | Classe Θ | f(1.000) | A menos que a anterior em n = 1.000 |
| --- | --- | --- | --- | --- | --- |
| v0 | código original do anexo | (5n³ + 48n² + 49n + 30)/6 | Θ(n³) | 841.341.505 | — |
| v1 | j começa em i, sai o `if (j >= i)` | (5n³ + 36n² + 55n + 30)/6 | Θ(n³) | 839.342.505 | 1.999.000 |
| v2 | soma acumulada, sai o laço do k | (7n² + 17n + 10)/2 | Θ(n²) | 3.508.505 | 835.834.000 |
| v3 | primeira volta do j fora do laço | (7n² + 11n + 10)/2 | Θ(n²) | 3.505.505 | 3.000 |
| v4 | menor prefixo, sai o laço do i (troca 1) | 11n − 1 | Θ(n) | 10.999 | 3.494.506 |
| v5 | Kadane (troca 2) | 9n | Θ(n) | 9.000 | 1.999 |
| v6 | Kadane com if/else, saem os cortes em zero | 8n − 1 | Θ(n) | 7.999 | 1.001 |

Cada f(n) é menor que a anterior para **todo n ≥ 1**, não só em n = 1.000: as diferenças n(2n − 1), 5S − n, 3n, (7n² − 11n + 12)/2, 2n − 1 e n + 1 são todas positivas. Em n = 1.000 a v6 faz 841.341.505 / 7.999 ≈ 105.180 vezes menos primitivas que a v0. Duas refatorações mudaram a classe: a v2 (Θ(n³) → Θ(n²)) e a v4 (Θ(n²) → Θ(n)). As outras quatro mudaram só constantes ou termos de ordem menor.

## Quando o contador alcança a f(n)

A f(n) conta o pior caso de cada `if`. O contador da Etapa 4 soma o que executou e, à parte, a folga dos `if` que não entraram; executadas + folga tem que dar f(n) em qualquer entrada. A folga é zero quando a entrada faz todo `if` entrar:

- **v4 e v5:** no vetor [−n, …, −2, −1], cada prefixo é menor que o anterior (todo `if (prefixo < menor)` e todo corte em zero entram) e cada elemento supera o `melhor` anterior. O contador dá exatamente 11n − 1 e 9n.
- **v6:** no vetor [1, 2, …, n], `atual` é sempre positivo (roda o ramo mais caro) e cada soma supera `melhor`. O contador dá exatamente 8n − 1.
- **v0 a v3:** nenhuma entrada zera a folga. A primeira comparação é a do trecho [0, 0], cuja soma é `v[0]` e empata com `melhor`, então pelo menos uma atribuição a `melhor` nunca roda. A f(n) dessas versões é um teto que a contagem real fica abaixo, e a folga mostra quanto.
