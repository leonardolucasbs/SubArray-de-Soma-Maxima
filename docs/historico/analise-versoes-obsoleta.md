HISTÓRICO OBSOLETO — Material anterior à revisão. A análise, as medições e os gráficos vigentes estão no diretório do projeto, em relatorio/ e resultados/.

# maxSub — Refatorações v1 a v6 (Etapas 2, 3 e 4)

Leonardo Lucas de Brito Silva – RGM: 38061805  
Lucca de Sena Barbosa – RGM: 383107238  
Cauã Augusto Machado de Negreiros – RGM: 38363194  
Turma 6 A · Noturno

**Regras de contagem (seção 4):**
- Atribuição, conta, comparação, incremento e `v[i]` custam 1.
- O teste do laço roda iterações + 1.
- Laço aninhado multiplica: para cada volta do de fora, o de dentro roda inteiro. É a convenção das listas; o `contemDuplicacao` da Aula 04 sai 3n² + 5n + 3 assim.
- Laço triangular criado nas refatorações (j começando em i ou em i + 1) fecha com 1 + 2 + ... + n = n(n+1)/2, como o enunciado manda.
- No if, conto o pior caso: ele entra sempre.

**Divisão das refatorações (seção 3):**
- Melhorias do próprio algoritmo (4): v1, v2, v3 e v6.
- Trocas de estratégia (2): v4 (prefixo) e v5 (Kadane).

Cada versão tem f(n) menor que a anterior para todo n ≥ 1.

---

## v0 — ponto de partida

```java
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
```

**f(n) = 5n³ + 8n² + 4n + 5 → Θ(n³)**  f(1.000) = 5.008.004.005

A análise completa está na Etapa 1.

---

## v1 — o j começa em i (limite de laço)

**Antes**
```java
for (int j = 0; j < n; j++) {
    if (j >= i) {
        ...
    }
}
```
**Depois**
```java
for (int j = i; j < n; j++) {
    ...
}
```

**O que mudou:** o `if (j >= i)` saiu e o j já começa em i.

**Por que a saída é a mesma:** quando j < i, o if dava falso e a volta não fazia nada. Começando em i, só essas voltas inúteis deixam de acontecer.

**Contagem**

O j roda n + (n − 1) + ... + 1 = n(n+1)/2 vezes (laço triangular). O k continua aninhado: conta n voltas para cada volta do j, como na v0.

```
c1  -> v[0]           1
c2  -> melhor =       1
c3  -> i = 0          1
c4  -> i <            n + 1
c5  -> i++            n
c6  -> j = i          n
c7  -> j <            n(n+1)/2 + n
c8  -> j++            n(n+1)/2
c9  -> soma = 0       n(n+1)/2
c10 -> k = i          n(n+1)/2
c11 -> k <=           (n + 1)·n(n+1)/2
c12 -> k++            n·n(n+1)/2
c13 -> v[k]           n·n(n+1)/2
c14 -> soma +         n·n(n+1)/2
c15 -> soma =         n·n(n+1)/2
c16 -> soma > melhor  n(n+1)/2
c17 -> melhor =       n(n+1)/2
c18 -> return         1
```

f(n) = 5·n·n(n+1)/2 + 7·n(n+1)/2 + 4n + 5

**f(n) = (5n³ + 12n² + 15n + 10)/2**

**Em n = 1.000:** 2.506.007.505, ou seja, **2.501.996.500 primitivas a menos** que a v0. Na v0, o bloco do k era contado nos n² pares; agora só nos n(n+1)/2 pares com j ≥ i.

**Θ(n³):** com c1 = 5/2 e c2 = 7/2, n0 = 8.
- n = 7: 1.209 > 1.200,5 → NÃO (vaza do teto)
- n = 8: 1.280 ≤ 1.729 ≤ 1.792 → sim

---

## v2 — soma acumulada (variável local)

**Antes**
```java
for (int j = i; j < n; j++) {
    int soma = 0;
    for (int k = i; k <= j; k++) {
        soma = soma + v[k];
    }
    if (soma > melhor) {
        melhor = soma;
    }
}
```
**Depois**
```java
int soma = 0;
for (int j = i; j < n; j++) {
    soma = soma + v[j];
    if (soma > melhor) {
        melhor = soma;
    }
}
```

**O que mudou:** o laço do k saiu. A `soma` passa a ser criada antes do j e vai acumulando.

**Por que a saída é a mesma:** a soma de i até j é igual à soma de i até j − 1 mais v[j]. Antes ela era recalculada do zero a cada j. Agora aproveita a conta da volta anterior. As somas comparadas são as mesmas, na mesma ordem.

**Contagem**
```
c1  -> v[0]           1
c2  -> melhor =       1
c3  -> i = 0          1
c4  -> i <            n + 1
c5  -> i++            n
c6  -> soma = 0       n
c7  -> j = i          n
c8  -> j <            n(n+1)/2 + n
c9  -> j++            n(n+1)/2
c10 -> v[j]           n(n+1)/2
c11 -> soma +         n(n+1)/2
c12 -> soma =         n(n+1)/2
c13 -> soma > melhor  n(n+1)/2
c14 -> melhor =       n(n+1)/2
c15 -> return         1
```

f(n) = 7·n(n+1)/2 + 5n + 5

**f(n) = (7n² + 17n + 10)/2**

**Em n = 1.000:** 3.508.505, ou seja, **2.502.499.000 primitivas a menos** que a v1.

**Θ(n²):** com c1 = 7/2 e c2 = 9/2, n0 = 10. **Mudou a classe.**
- n = 9: 365 > 364,5 → NÃO (vaza do teto)
- n = 10: 350 ≤ 440 ≤ 450 → sim

---

## v3 — primeiro elemento fora do laço, j começa em i + 1 (teste desnecessário)

**Antes**
```java
int soma = 0;
for (int j = i; j < n; j++) {
    soma = soma + v[j];
    if (soma > melhor) {
        melhor = soma;
    }
}
```
**Depois**
```java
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
```

**O que mudou:** a primeira volta do j (j = i) fazia `soma = 0 + v[i]`. Agora a soma já começa em `v[i]`, e o laço começa em i + 1.

**Por que a saída é a mesma:** a primeira volta continua acontecendo, só que fora do laço. A soma `v[i]` é comparada do mesmo jeito. Sai o `soma = 0`, junto com o teste, o incremento e a soma com zero dessa volta.

**Contagem**

O j roda (n − 1) + (n − 2) + ... + 0 = n(n−1)/2 vezes.

```
c1  -> v[0]           1
c2  -> melhor =       1
c3  -> i = 0          1
c4  -> i <            n + 1
c5  -> i++            n
c6  -> v[i]           n
c7  -> soma =         n
c8  -> soma > melhor  n
c9  -> melhor =       n
c10 -> i + 1          n
c11 -> j =            n
c12 -> j <            n(n−1)/2 + n
c13 -> j++            n(n−1)/2
c14 -> v[j]           n(n−1)/2
c15 -> soma +         n(n−1)/2
c16 -> soma =         n(n−1)/2
c17 -> soma > melhor  n(n−1)/2
c18 -> melhor =       n(n−1)/2
c19 -> return         1
```

f(n) = 7·n(n−1)/2 + 9n + 5

**f(n) = (7n² + 11n + 10)/2**

**Em n = 1.000:** 3.505.505, ou seja, **3.000 primitivas a menos** que a v2. Só a constante mudou.

**Θ(n²):** com c1 = 7/2 e c2 = 9/2, n0 = 7.
- n = 6: 164 > 162 → NÃO (vaza do teto)
- n = 7: 171,5 ≤ 215 ≤ 220,5 → sim

---

## v4 — prefixo e menor prefixo (troca de estratégia 1)

**Antes:** os dois laços da v3 (i e j).

**Depois**
```java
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
```

**O que mudou:** o laço do i saiu. Um laço só passa pelo vetor guardando a soma até ali (`prefixo`) e o menor prefixo já visto (`menor`). A posição 0 é resolvida antes do laço, então ele começa em 1.

**Por que a saída é a mesma:** a soma de i até j é igual ao prefixo até j menos o prefixo antes de i. Para um fim j fixo, a maior soma vem do menor prefixo antes de i, e é isso que o `menor` guarda.
- O `menor` começa em 0, que é o prefixo antes do primeiro elemento.
- Ele só é atualizado depois da comparação, então o subvetor nunca fica vazio.
- Na posição 0, a v3 comparava `v[0]` com `melhor = v[0]`, o que nunca muda nada. Por isso essa comparação não precisa existir.

**Justificativa da troca:** na v3, para cada fim j, o algoritmo testava todos os começos i. Com o menor prefixo, o melhor começo já está guardado, então o laço do i não precisa mais existir.

**Contagem**
```
c1  -> v[0]            1
c2  -> melhor =        1
c3  -> v[0]            1
c4  -> prefixo =       1
c5  -> menor = 0       1
c6  -> prefixo < menor  1
c7  -> menor =         1
c8  -> j = 1           1
c9  -> j <             n
c10 -> j++             n − 1
c11 -> v[j]            n − 1
c12 -> prefixo +       n − 1
c13 -> prefixo =       n − 1
c14 -> prefixo - menor  n − 1
c15 -> > melhor        n − 1
c16 -> prefixo - menor  n − 1
c17 -> melhor =        n − 1
c18 -> prefixo < menor  n − 1
c19 -> menor =         n − 1
c20 -> return          1
```

f(n) = 9 + n + 10(n − 1)

**f(n) = 11n − 1**

**Em n = 1.000:** 10.999, ou seja, **3.494.506 primitivas a menos** que a v3.

**Θ(n):** com c1 = 10 e c2 = 11, n0 = 1. **Mudou a classe.**
- n = 1: 10 ≤ 10 ≤ 11 → sim

*O c1 fica abaixo do líder (11) porque o termo de baixo é negativo (−1).*

---

## v5 — Kadane (troca de estratégia 2)

**Antes:** o prefixo e o menor prefixo da v4.

**Depois**
```java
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
```

**O que mudou:** em vez de guardar dois valores (`prefixo` e `menor`) e subtrair, guarda só `atual`. Ela é a maior soma de um subvetor que termina na posição i.

**Por que a saída é a mesma:** `atual` é exatamente o `prefixo − menor` da v4.
- Quando a v4 encontraria um prefixo menor, ou seja, quando a soma ficou negativa, a v5 zera, porque uma soma negativa só atrapalha quem vem depois.
- Num vetor só de negativos, a comparação com `melhor` acontece antes de zerar, então o maior elemento continua sendo guardado.

**Justificativa da troca:** saem a subtração repetida e a variável `menor`, porque `atual` resume as duas.

**Contagem**
```
c1  -> v[0]           1
c2  -> melhor =       1
c3  -> v[0]           1
c4  -> atual =        1
c5  -> atual < 0      1
c6  -> atual = 0      1
c7  -> i = 1          1
c8  -> i <            n
c9  -> i++            n − 1
c10 -> v[i]           n − 1
c11 -> atual +        n − 1
c12 -> atual =        n − 1
c13 -> atual > melhor  n − 1
c14 -> melhor =       n − 1
c15 -> atual < 0      n − 1
c16 -> atual = 0      n − 1
c17 -> return         1
```

f(n) = 8 + n + 8(n − 1)

**f(n) = 9n**

**Em n = 1.000:** 9.000, ou seja, **1.999 primitivas a menos** que a v4.

**Θ(n):** com c1 = 9 e c2 = 10, n0 = 1.
- n = 1: 9 ≤ 9 ≤ 10 → sim

---

## v6 — Kadane enxuto (teste desnecessário)

**Antes**
```java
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
```
**Depois**
```java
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
```

**O que mudou:** os dois `if (atual < 0) atual = 0` saíram. A decisão de recomeçar virou um if/else só, antes da soma.

**Por que a saída é a mesma:**
- Na v5, quando a soma não é positiva, ela vira 0 e depois recebe `0 + v[i]`, o que é o mesmo que `atual = v[i]`.
- A v6 faz isso direto. A diferença é que ela recomeça também quando `atual` é 0, e `0 + v[i]` e `v[i]` dão o mesmo valor.
- O `melhor` é comparado com o mesmo `atual` nas duas versões.

**Contagem** (pior caso: o ramo do if, que tem 3 primitivas, contra 2 do else)
```
c1  -> v[0]           1
c2  -> melhor =       1
c3  -> v[0]           1
c4  -> atual =        1
c5  -> i = 1          1
c6  -> i <            n
c7  -> i++            n − 1
c8  -> atual > 0      n − 1
c9  -> v[i]           n − 1
c10 -> atual +        n − 1
c11 -> atual =        n − 1
c12 -> atual > melhor  n − 1
c13 -> melhor =       n − 1
c14 -> return         1
```

f(n) = 6 + n + 7(n − 1)

**f(n) = 8n − 1**

**Em n = 1.000:** 7.999, ou seja, **1.001 primitivas a menos** que a v5.

**Θ(n):** com c1 = 7 e c2 = 8, n0 = 1.
- n = 1: 7 ≤ 7 ≤ 8 → sim

---

## Tabela de evolução

| versão | o que mudou | f(n) | classe Θ | f(1.000) |
|---|---|---|---|---|
| v0 | original | 5n³ + 8n² + 4n + 5 | Θ(n³) | 5.008.004.005 |
| v1 | j começa em i, sai o if | (5n³ + 12n² + 15n + 10)/2 | Θ(n³) | 2.506.007.505 |
| v2 | soma acumulada, sai o k | (7n² + 17n + 10)/2 | Θ(n²) | 3.508.505 |
| v3 | primeiro elemento fora, j em i + 1 | (7n² + 11n + 10)/2 | Θ(n²) | 3.505.505 |
| v4 | prefixo e menor prefixo | 11n − 1 | Θ(n) | 10.999 |
| v5 | Kadane | 9n | Θ(n) | 9.000 |
| v6 | Kadane enxuto | 8n − 1 | Θ(n) | 7.999 |

Em n = 1.000, a v6 faz cerca de **626 mil vezes menos primitivas** que a v0.

---

## Etapa 3 — Teste de equivalência

O arquivo `TesteEquivalencia.java` compara a v1 até a v6 com a v0. São 1.000 vetores aleatórios, com tamanho de 1 a 60 e valores de −100 a 100, mais 14 casos de borda:
- 1 elemento: positivo, negativo e zero
- 2 elementos
- todos iguais: positivos, negativos e zeros
- já ordenado e ordem inversa
- só negativos, crescente e decrescente
- o exemplo clássico
- um negativo grande no meio
- um positivo cercado de negativos

**Resultado:** v1 a v6 deram a mesma saída da v0 nos 1.014 casos.

---

## Etapa 4 — Contador de primitivas

O `VersoesContadas.java` tem as mesmas versões, com uma variável que soma 1 a cada primitiva executada. Como a f(n) conta o pior caso, o contador também guarda a **folga**: o que a f(n) conta mas não rodou de verdade.
- os ifs que não entraram;
- na v0 e na v1, as voltas do k que a convenção conta como n, mas que na execução são só j − i + 1.

**executadas + folga = f(n)**, exatamente, em todas as versões, para n = 1, 2, 10, 100 e 300, com entrada aleatória e com entrada crescente. Exemplos em n = 100:

| versão | entrada | executadas | folga | soma | f(100) |
|---|---|---|---|---|---|
| v0 | crescente | 909.204 | 4.171.201 | 5.080.405 | 5.080.405 |
| v0 | aleatória | 909.125 | 4.171.280 | 5.080.405 | 5.080.405 |
| v1 | crescente | 889.304 | 1.671.451 | 2.560.755 | 2.560.755 |
| v4 | crescente | 999 | 100 | 1.099 | 1.099 |
| v6 | crescente | 799 | 0 | 799 | 799 |

Na v6, com o vetor todo positivo, todo if entra, e o contador dá a f(n) sem folga nenhuma. Na v0 e na v1 a folga é grande porque o k roda, na prática, bem menos que n vezes por par: a f(n) delas é um teto.

## Etapa 4 — Tempo (máquina de teste: Linux, 2 núcleos, Java 21)

São 8 tamanhos de n (125 até 16.000) e 5 repetições, usando a mediana. A JVM é aquecida antes de medir. A v0 e a v1 param em n = 2.000, porque a partir daí ficam lentas demais.

| versão | n = 1.000 | n = 2.000 | n = 16.000 |
|---|---|---|---|
| v0 | 52,3 ms | 393,4 ms | — |
| v1 | 52,9 ms | 455,8 ms | — |
| v2 | 0,18 ms | 0,82 ms | 40,3 ms |
| v3 | 0,18 ms | 0,76 ms | 44,8 ms |
| v4 | 5,1 µs | 9,7 µs | 6,8 µs |
| v5 | 4,0 µs | 9,2 µs | 6,4 µs |
| v6 | 5,2 µs | 10,7 µs | 6,4 µs |

**Ganho total em n = 2.000:** a v6 foi cerca de **37 mil vezes mais rápida** que a v0. Pela f(n), a diferença seria de 2,5 milhões de vezes, porque a f(n) da v0 conta o k como n voltas em todos os pares. Essa diferença entre medição e teoria entra na Etapa 5.

Os gráficos obrigatórios são `tempo_x_n.png` e `razao_x_n.png`. **Rodem de novo na máquina de vocês** e anotem processador e memória: estes números são da máquina onde eu testei.
