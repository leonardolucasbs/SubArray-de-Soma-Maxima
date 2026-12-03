# Etapa 3 — Provar que continua certo

Toda versão tem que dar a mesma saída da v0. O teste automático `TesteEquivalencia.java` roda a v0 em cada entrada e compara a saída de v1, v2, v3, v4, v5 e v6 com ela. Se alguma versão divergir, o teste imprime a entrada e termina com erro. Pela seção 3 do enunciado, uma versão que divergisse em algum teste não contaria como refatoração.

## Entradas testadas

| Grupo | Entradas | O que cobre |
| --- | --- | --- |
| Casos de borda | 20 | os casos pedidos no enunciado e outros que testam o problema (tabela abaixo) |
| Aleatórias | 1.000 | tamanho de 1 a 60 e valores de −100 a 100, semente fixa 2026 (reproduzível) |
| Exaustivas | 3.905 | todos os vetores de tamanho 1 a 5 com valores em {−2, −1, 0, 1, 2}: 5 + 25 + 125 + 625 + 3.125 |
| **Total** | **4.925** | 6 comparações por entrada: **29.550 comparações com a v0** |

| Caso de borda pedido no enunciado | Entradas usadas |
| --- | --- |
| vetor de 1 elemento | `[7]`, `[−7]`, `[0]` |
| todos iguais | `[4, 4, 4, 4, 4]`, `[−3, −3, −3, −3]`, `[0, 0, 0]` |
| já ordenado | `[1, 2, 3, 4, 5, 6]` |
| ordem inversa | `[6, 5, 4, 3, 2, 1]` |
| negativos | `[−1, −2, −3, −4]`, `[−4, −3, −2, −1]` (a resposta é o maior elemento) |
| outros | exemplo clássico `[−2, 1, −3, 4, −1, 2, 1, −5, 4]`, negativo grande no meio `[5, −100, 5]`, positivo cercado `[−5, 10, −5]`, 2 elementos `[−1, 3]`, máximo repetido, máximo no início, no meio e no fim, sinais alternados e um vetor aleatório de 320 elementos |

## Resultado

```
OK: v1 a v6 deram a mesma saída da v0 em 4925 casos (20 dirigidos + 1000 aleatórios + 3905 exaustivos)
```

Nenhuma divergência. As seis refatorações valem. [Saída completa](../resultados/etapa-3/teste-equivalencia.txt)

**Domínio.** O vetor tem pelo menos um elemento, e as somas cabem em `int`. Fora disso as versões podem divergir por estouro: em `[Integer.MIN_VALUE, −1]` a soma −2.147.483.649 não cabe em `int`, a v0 devolve 2.147.483.647 e v4, v5 e v6 devolvem −1. O teste registra esse caso à parte, como diagnóstico, fora das 4.925 entradas. No experimento, |v[i]| ≤ 100 e n ≤ 16.000, então nenhuma soma passa de 1.600.000.

## Teste do contador de primitivas

O `TesteContador.java` confere o contador de cada versão contra duas referências calculadas sem usar o contador:

1. **A f(n) do relatório.** Para toda entrada, **executadas + folga = f(n)**, em que a folga soma os corpos de `if` que o pior caso conta mas que não rodaram (a regra da seção 4).
2. **A contagem exata da entrada.** Um oráculo (`ContagemExata.java`) calcula, a partir do vetor e com somas de prefixos em `long`, quantas vezes cada `if` entra em cada versão e daí quantas primitivas rodaram. O contador tem que dar exatamente esse número.

Também fixamos no teste alguns totais contados à mão:

| Entrada | v0 | v1 | v2 | v3 | v4 | v5 | v6 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [1] e [0] | 21 | 20 | 16 | 13 | 9 | 8 | 7 |
| [−1] | 21 | 20 | 16 | 13 | 10 | 9 | 7 |
| [1, 2] | 58 | 52 | 34 | 28 | 19 | 16 | 15 |
| [−2, −1] | 58 | 52 | 34 | 28 | 21 | 18 | 14 |

Exemplo, v0 em [1]: 2 (linha 2) + 4 (laço do i: i = 0, dois testes, i++) + 4 (laço do j) + 1 (`j >= i`) + 1 (`soma = 0`) + 4 (laço do k) + 3 (linha 8) + 1 (`soma > melhor`, que dá falso porque 1 empata com `melhor`) + 1 (`return`) = 21. A f(1) da v0 é 22: a diferença é a atribuição `melhor = soma`, que o pior caso conta e que aqui não rodou (folga 1).

Foram 639 entradas × 7 versões = **4.473 conferências**, todas com saída igual à da v0, contagem igual ao oráculo e executadas + folga = f(n). O teste também confere os sete valores de f(1.000), o melhor caso da v0, que cada f(n) é menor que a anterior para todo n de 1 a 1.000 e que nas entradas de pior caso de v4, v5 e v6 (Etapa 2) o contador dá exatamente f(n), com folga zero. [Saída completa](../resultados/etapa-3/teste-contador.txt)
