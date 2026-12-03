# Etapa 5 — Conclusão

## Qual refatoração rendeu mais e por quê?

Ganho de cada refatoração sobre a anterior, em n = 2.000 (o maior n em que as sete rodam):

| Refatoração | Tempo antes → depois | Ganho medido | Ganho pela f(n) | Classe |
| --- | --- | --- | --- | --- |
| v0 → v1 | 268,82 ms → 269,31 ms | 1,00× | 1,001× | Θ(n³) → Θ(n³) |
| **v1 → v2** | **269,31 ms → 0,414 ms** | **650×** | **477×** | **Θ(n³) → Θ(n²)** |
| v2 → v3 | 0,414 ms → 0,412 ms | 1,01× | 1,000× | Θ(n²) → Θ(n²) |
| **v3 → v4** | **0,412 ms → 1,027 µs** | **401×** | **637×** | **Θ(n²) → Θ(n)** |
| v4 → v5 | 1,027 µs → 1,237 µs | 0,83× (piorou) | 1,22× | Θ(n) → Θ(n) |
| v5 → v6 | 1,237 µs → 0,569 µs | 2,17× | 1,13× | Θ(n) → Θ(n) |

**A v2 foi a que mais rendeu:** 650 vezes mais rápida que a v1 e 268,9 ms a menos por chamada. Ela tirou o laço do k: em vez de recalcular cada soma do zero, estende a soma anterior com uma adição só. Com isso cada par (i, j) passa a custar uma volta, e não j − i + 1 voltas, e o algoritmo cai de Θ(n³) para Θ(n²). **A segunda foi a v4** (401 vezes), que troca a busca pelo melhor começo por um menor prefixo guardado numa variável e cai de Θ(n²) para Θ(n). Essas duas explicam praticamente todo o ganho total: multiplicando os seis ganhos da tabela chega-se aos 472.681× da Etapa 4, e só a v2 e a v4 juntas dão 650 × 401 ≈ 260.000×. Como mudam a classe, o ganho delas cresce junto com n: quanto maior o vetor, mais elas rendem.

## Alguma mudou a classe, ou todas só as constantes?

Duas mudaram a classe: **a v2 (Θ(n³) → Θ(n²)) e a v4 (Θ(n²) → Θ(n))**. As outras quatro mudaram só constantes ou termos de ordem menor: a v1 tirou n(2n − 1) primitivas sem mexer no termo n³; a v3 tirou 3n; a v5 tirou 2n − 1 e a v6 tirou n + 1. O tempo medido confirma as classes: dobrando n, a v0 ficou 8,15 vezes mais lenta (1.000 → 2.000), a v3 4,02 vezes e a v4 e a v6 2,02 e 2,09 vezes (8.000 → 16.000), perto de 2³, 2² e 2.

## Onde a medição e a teoria discordaram, e a nossa explicação

**1. A v5 ficou mais lenta que a v4, e a v6 ficou 2,17 vezes mais rápida que a v5 (compilador).** Pela f(n), a v5 deveria ser 1,22 vez mais rápida que a v4, e a v6 1,13 vez mais rápida que a v5. Nossa explicação é a forma como o compilador JIT da JVM traduziu os `if` da v4 e da v5. Em vez de um desvio (pular ou não o corpo do `if`), ele usou um **movimento condicional** (a instrução cmov do processador), que calcula a condição e faz a atribuição em toda volta. Isso cria uma cadeia de espera entre as voltas: na v5, a próxima soma precisa do resultado do `if (atual < 0)` da volta atual. Com um desvio comum, o processador adivinha o resultado e segue sem esperar, e aqui ele acerta quase sempre: pelo contador, na entrada aleatória com n = 2.000, a v5 só zera a soma ou bate recorde 92 vezes em 2.000 posições. É curioso que, com o cmov, a máquina passa a pagar o pior caso do `if` em toda volta, como na conta da f(n).

Para testar a explicação, rodamos o mesmo experimento com o cmov desligado (`java -XX:ConditionalMoveLimit=0 -cp out Experimento resultados/etapa-5-sem-cmov`):

| Mediana | v4, n = 2.000 | v5, n = 2.000 | v6, n = 2.000 | v4, n = 16.000 | v5, n = 16.000 | v6, n = 16.000 |
| --- | --- | --- | --- | --- | --- | --- |
| Padrão | 1.027 ns | 1.237 ns | 569 ns | 8.363 ns | 9.850 ns | 4.525 ns |
| Sem cmov | 625 ns | 544 ns | 544 ns | 5.313 ns | 4.613 ns | 4.488 ns |

Sem o cmov, a v4 e a v5 ficaram de 1,6 a 2,3 vezes mais rápidas, e a ordem se aproximou da teoria: a v4 passou a ser a mais lenta das três nos 11 tamanhos, e a v5 e a v6 ficaram próximas, com a v6 mais rápida em 8 dos 11. A v6 quase não mudou, e a v0 e a v2 também não (268,8 → 268,5 ms e 0,414 → 0,413 ms em n = 2.000), o que indica que nelas o cmov não pesava. A escolha entre desvio e cmov é do JIT, a partir do que ele observa enquanto o programa roda, e não aparece no código Java. É uma diferença que a contagem de primitivas não tem como prever. [Resultados sem cmov](../resultados/etapa-5-sem-cmov/tempos-medianas.csv)

**2. O ganho total medido (472.681×) passou da razão entre as f(n) (418.694×).** A f(n) conta o pior caso dos `if`. Na v0 isso quase não pesa: a folga é 2.000.913 primitivas num total de 6,7 bilhões (0,03%). Na v6 pesa 12,5%: na entrada aleatória ela executou 14.004 primitivas, não as 15.999 da f(2.000). Dividindo as primitivas que de fato rodaram, 6.696.682.092 / 14.004 ≈ 478.198, o resultado fica a 1,2% do ganho medido. A diferença veio da regra do pior caso, não da máquina.

**3. Uma primitiva custa de 0,03 a 0,07 ns, dependendo da versão.** Um ciclo do processador (até 5,1 GHz) dura cerca de 0,2 ns, então várias primitivas rodam no mesmo ciclo: o processador executa operações independentes em paralelo. O que limita a velocidade é a cadeia de operações em que cada volta depende da anterior, aqui a soma acumulada. Em n = 2.000, cada volta do laço mais interno levou 0,201 ns na v0 (laço do k) e 0,207 ns na v2 (laço do j), cerca de um ciclo nas duas, embora a volta da v0 tenha 5 primitivas e a da v2 tenha 7. Por isso a razão tempo ÷ f(n) da v2 (0,030) é menor que a da v0 (0,040). O modelo de custo 1 por primitiva acerta como o trabalho cresce com n (cada linha do gráfico tempo ÷ f(n) fica parada), mas não quanto tempo cada primitiva leva.

**4. A v1 e a v3 não ficaram mais rápidas.** Aqui a teoria e a medição não chegam a discordar: em n = 2.000 a v1 tira 0,12% das primitivas da v0 e a v3 tira 0,04% das da v2, e a variação entre repetições de uma mesma medida é maior que isso (as 15 medidas da v0 em n = 2.000 variaram de 265,5 a 275,1 ms). Além disso, o trabalho que a v1 tira é o mais barato: nas voltas com j < i, o `if (j >= i)` dá falso sempre do mesmo jeito, e o processador acerta essa previsão.

**5. Cache.** Não vimos efeito de cache. O vetor da v0 e da v1 (até 2.000 inteiros, 8 KB) cabe na cache L1 de 32 KB do núcleo, e o maior vetor (16.000 inteiros, 64 KB) cabe na L2 de 1 MB. Quando o vetor passa do tamanho da L1 (n acima de 8.192), a razão tempo ÷ f(n) da v2 e da v3 continua em 0,030, porque elas leem o vetor em ordem e o processador traz os próximos dados antes de serem usados.

**6. O que não conseguimos explicar com certeza.** Na v0 e na v1, a razão tempo ÷ f(n) subiu de 0,030 para 0,040 entre n = 200 e 2.000: cada volta do laço do k passou de 0,153 para 0,201 ns. Nossa hipótese é a frequência do processador: em n = 2.000 cada chamada da v0 mantém o núcleo ocupado por 0,27 s sem pausa, e o processador pode baixar o clock sob carga contínua, enquanto em n = 200 cada chamada dura 0,2 ms. Não medimos a frequência durante a execução, então isso fica como hipótese.

**Em resumo**, a análise acertou o que importa para escolher um algoritmo: as classes, a ordem de grandeza dos ganhos e quais refatorações valem a pena (as que mudam a classe). Onde ela erra é nas constantes, entre versões da mesma classe: qual de três versões lineares é a mais rápida depende de como o compilador traduz o código e do que o processador consegue fazer em paralelo, e não só de quantas primitivas cada uma tem.
