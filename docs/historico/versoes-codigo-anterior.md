# maxSub — Versões do código

As sete implementações abaixo correspondem ao [código canônico em Java](maxsub-projeto%20%283%29/projeto/src/Versoes.java).

## v0 — original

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

Testa todos os trechos possíveis. O i é o começo, o j é o fim, e o k soma o trecho do zero.

---

## v1 — o j começa em i

```java
public static int v1(int[] v, int n) {
    int melhor = v[0];
    for (int i = 0; i < n; i++) {
        for (int j = i; j < n; j++) {
            int soma = 0;
            for (int k = i; k <= j; k++) {
                soma = soma + v[k];
            }
            if (soma > melhor) {
                melhor = soma;
            }
        }
    }
    return melhor;
}
```

**O que mudou:** o j passou a começar em i, e o `if (j >= i)` saiu. As voltas em que o fim vinha antes do começo não faziam nada e deixaram de acontecer.

---

## v2 — soma acumulada

```java
public static int v2(int[] v, int n) {
    int melhor = v[0];
    for (int i = 0; i < n; i++) {
        int soma = 0;
        for (int j = i; j < n; j++) {
            soma = soma + v[j];
            if (soma > melhor) {
                melhor = soma;
            }
        }
    }
    return melhor;
}
```

**O que mudou:** o laço do k saiu. A soma de i até j é a soma de i até j − 1 mais v[j]. Em vez de recalcular do zero a cada j, a `soma` vai acumulando.

---

## v3 — primeiro elemento fora do laço

```java
public static int v3(int[] v, int n) {
    int melhor = v[0];
    for (int i = 0; i < n; i++) {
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
    }
    return melhor;
}
```

**O que mudou:** a primeira volta do j fazia `soma = 0 + v[i]`. Agora a soma já começa em `v[i]`, essa primeira comparação acontece antes do laço, e o j começa em i + 1.

---

## v4 — prefixo e menor prefixo (troca de estratégia 1)

```java
public static int v4(int[] v, int n) {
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
}
```

**O que mudou:** o laço do i saiu. A soma de i até j é o prefixo até j menos o prefixo antes de i. Então, para cada fim j, a melhor soma vem do **menor prefixo** visto até ali.
- O código guarda dois valores: a soma até a posição atual (`prefixo`) e o menor prefixo (`menor`).
- O `menor` só é atualizado depois da comparação, para o trecho nunca ficar vazio.

---

## v5 — Kadane (troca de estratégia 2)

```java
public static int v5(int[] v, int n) {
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
}
```

**O que mudou:** em vez de guardar `prefixo` e `menor` e subtrair, guarda só `atual`, que antes do corte é a melhor soma de um trecho não vazio terminado em i. Depois do corte, atual guarda o máximo entre zero e essa soma para iniciar a próxima iteração.

---

## v6 — Kadane enxuto

```java
public static int v6(int[] v, int n) {
    int melhor = v[0];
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
    return melhor;
}
```

**O que mudou:** os dois `if (atual < 0) atual = 0` saíram. A decisão virou um if/else só, antes da soma: se a soma que vinha é positiva, continua o trecho; se não, recomeça em `v[i]`.
