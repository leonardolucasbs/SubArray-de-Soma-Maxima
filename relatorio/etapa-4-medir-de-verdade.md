# Etapa 4 — Medir de verdade

## Máquina, linguagem e protocolo

Todas as versões estão em Java, no mesmo arquivo `Versoes.java`, e foram medidas na mesma execução, com a mesma entrada e a mesma JVM.

| Item | Valor |
| --- | --- |
| Processador | AMD Ryzen 5 7600 6-Core Processor (6 núcleos físicos, 12 lógicos) |
| Memória | 33.515.024.384 bytes (31,2 GiB) de RAM física visível ao sistema |
| Sistema | Windows 11 10.0 (amd64), equipamento ASUS |
| Linguagem | Java 25.0.1+8-LTS (Oracle), Java HotSpot 64-Bit Server VM, configuração padrão (a única opção passada foi a codificação UTF-8 da saída) |
| Data | 2 de dezembro de 2026, 21h20 |

[Registro gerado pelo programa](../resultados/etapa-4/maquina.txt)

- **Cronômetro.** `System.nanoTime()`, como pede a seção 5 do enunciado. Só a chamada do algoritmo fica dentro do cronômetro: gerar a entrada, contar primitivas, imprimir e gravar ficam fora. O resultado de cada chamada é somado numa variável impressa no fim, para o compilador não apagar o cálculo.
- **Entrada.** Valores aleatórios entre −100 e 100, como pede o anexo do tema 6, gerados com semente fixa (`Random(2026 + n)`). Para cada n, todas as versões recebem o mesmo vetor. O algoritmo não altera o vetor, então não é preciso copiá-lo entre repetições.
- **Tamanhos.** Oito tamanhos de n na faixa sugerida pelo anexo (100, 200, 400, 600, 800, 1.000, 1.500 e 2.000), com as sete versões. A v0 e a v1 param em 2.000 (a v0 já leva 0,27 s por chamada ali); as outras cinco seguem em 4.000, 8.000 e 16.000.
- **Aquecimento da JVM.** Antes de medir, cada versão roda várias vezes num vetor de 128 elementos (100 chamadas das cúbicas, 1.200 das quadráticas, 16.000 das lineares) e mais 3 vezes em cada tamanho. Isso dá tempo de o compilador JIT compilar o código.
- **Repetições e mediana.** 15 repetições por versão e tamanho (o mínimo pedido é 5); usamos a mediana, o 8º dos 15 tempos ordenados. A ordem é intercalada: cada rodada passa por todos os tamanhos e, em cada tamanho, por todas as versões, girando a ordem de uma rodada para a outra. Assim uma mudança no estado da máquina durante a execução (frequência do processador, outro programa) atinge todas as versões e tamanhos igualmente, em vez de virar um degrau num n específico.
- **Versões lineares.** Uma chamada da v4, v5 ou v6 leva menos de 1 µs para n pequeno, perto da resolução do relógio. Por isso cada medida delas cronometra um lote de max(16, 262.144/n) chamadas seguidas e divide pelo número de chamadas.

## Contador de primitivas

O arquivo `VersoesContadas.java` tem as mesmas sete versões com uma variável que soma 1 a cada primitiva executada, seguindo linha por linha a contagem das Etapas 1 e 2 (cada `Contador.soma(k)` tem um comentário dizendo quais primitivas conta). Ele fica separado de `Versoes.java` para não atrapalhar a medição de tempo.

A f(n) conta o pior caso de cada `if` (seção 4). Numa entrada qualquer, alguns `if` não entram, e o contador soma essas primitivas que não rodaram numa segunda variável, a **folga**. Se a contagem linha por linha está certa, **executadas + folga = f(n)** em qualquer entrada, e numa entrada de pior caso a folga é zero.

O contador rodou nas sete versões, nos oito tamanhos do cronômetro (100 a 2.000) e em n = 1, 2 e 10, com três entradas: a aleatória do cronômetro (o mesmo vetor), [1, 2, …, n] e [−n, …, −2, −1]. Foram 11 tamanhos × 3 entradas × 7 versões = **231 contagens, e em todas as 231 executadas + folga = f(n)**. Em todas, o número de executadas também bateu com a contagem exata calculada pelo oráculo da Etapa 3.

**Entrada aleatória do cronômetro, n = 1.000**

| Versão | Executadas | Folga dos `if` | Executadas + folga | f(1.000) | Bate? |
| --- | --- | --- | --- | --- | --- |
| v0 | 840.841.068 | 500.437 | 841.341.505 | 841.341.505 | sim |
| v1 | 838.842.068 | 500.437 | 839.342.505 | 839.342.505 | sim |
| v2 | 3.008.068 | 500.437 | 3.508.505 | 3.508.505 | sim |
| v3 | 3.005.068 | 500.437 | 3.505.505 | 3.505.505 | sim |
| v4 | 8.133 | 2.866 | 10.999 | 10.999 | sim |
| v5 | 7.094 | 1.906 | 9.000 | 9.000 | sim |
| v6 | 6.985 | 1.014 | 7.999 | 7.999 | sim |

Nas quatro primeiras versões a folga é a mesma, 500.437 = P − 63: das P = 500.500 comparações `soma > melhor`, só 63 encontraram um recorde. É o mesmo número nas quatro porque elas comparam as mesmas somas na mesma ordem.

**Entradas de pior caso, n = 2.000.** Nas entradas da Etapa 2 que fazem todo `if` entrar, o contador dá exatamente a f(n), sem folga: v4 e v5 em [−2.000, …, −1] executam 21.999 = 11·2.000 − 1 e 18.000 = 9·2.000 primitivas, e a v6 em [1, …, 2.000] executa 15.999 = 8·2.000 − 1. Isso aconteceu nos 11 tamanhos. Somando dois casos da v6 com n = 1, em que o laço não dá nenhuma volta e não há `if` para deixar de entrar, são 35 linhas com executadas = f(n). Na v0 a v3 nenhuma entrada zera a folga (a primeira comparação sempre empata). [Todas as 231 contagens](../resultados/etapa-4/contador-primitivas.csv)

## Tempo de execução (mediana de 15)

As colunas de v0 a v3 estão em **milissegundos** e as de v4 a v6 em **microssegundos**.

| n | v0 (ms) | v1 (ms) | v2 (ms) | v3 (ms) | v4 (µs) | v5 (µs) | v6 (µs) |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 100 | 0,0332 | 0,0313 | 0,0026 | 0,0024 | 0,049 | 0,058 | 0,039 |
| 200 | 0,2065 | 0,2064 | 0,0059 | 0,0058 | 0,098 | 0,119 | 0,072 |
| 400 | 1,8338 | 1,8199 | 0,0193 | 0,0190 | 0,205 | 0,245 | 0,142 |
| 600 | 6,6490 | 6,6941 | 0,0406 | 0,0393 | 0,315 | 0,371 | 0,203 |
| 800 | 16,3593 | 16,6780 | 0,0693 | 0,0683 | 0,422 | 0,486 | 0,248 |
| 1.000 | 32,9774 | 32,9280 | 0,1074 | 0,1067 | 0,518 | 0,619 | 0,345 |
| 1.500 | 113,3692 | 113,3197 | 0,2364 | 0,2360 | 0,774 | 0,925 | 0,432 |
| 2.000 | 268,8150 | 269,3084 | 0,4143 | 0,4117 | 1,027 | 1,237 | 0,569 |
| 4.000 | — | — | 1,6452 | 1,6473 | 2,125 | 2,495 | 1,263 |
| 8.000 | — | — | 6,6497 | 6,6703 | 4,150 | 4,938 | 2,166 |
| 16.000 | — | — | 26,6727 | 26,8026 | 8,363 | 9,850 | 4,525 |

O crescimento confere com as classes: de n = 1.000 para 2.000 o tempo da v0 multiplicou por 8,15 (cúbica: 2³ = 8); de 8.000 para 16.000 o da v3 multiplicou por 4,02 (quadrática: 2² = 4) e os da v4 e da v6 por 2,02 e 2,09 (lineares: 2). Em n = 2.000, as 15 medidas da v0 ficaram entre 265,5 e 275,1 ms. [Medianas](../resultados/etapa-4/tempos-medianas.csv) · [Todas as 1.065 medidas](../resultados/etapa-4/tempos-todas-medicoes.csv)

![Tempo × n das sete versões no mesmo plano (escala logarítmica nos dois eixos).](../resultados/etapa-4/grafico-tempo-x-n.png)

## Tempo ÷ f(n) × n

Cada ponto é a mediana do tempo, em nanossegundos, dividida pela f(n) da versão.

| n | v0 | v1 | v2 | v3 | v4 | v5 | v6 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 100 | 0,0363 | 0,0350 | 0,0725 | 0,0675 | 0,0444 | 0,0650 | 0,0492 |
| 400 | 0,0336 | 0,0335 | 0,0343 | 0,0338 | 0,0466 | 0,0680 | 0,0444 |
| 1.000 | 0,0392 | 0,0392 | 0,0306 | 0,0304 | 0,0471 | 0,0688 | 0,0431 |
| 2.000 | 0,0401 | 0,0403 | 0,0296 | 0,0294 | 0,0467 | 0,0687 | 0,0355 |
| 16.000 | — | — | 0,0298 | 0,0299 | 0,0475 | 0,0684 | 0,0354 |

Como a análise prevê, a razão de cada versão fica praticamente parada quando n cresce. De n = 100 a 16.000, um aumento de 160 vezes em n, a da v4 fica entre 0,044 e 0,048 e a da v5 entre 0,065 e 0,069. A da v2 e a da v3 ficam entre 0,029 e 0,032 de n = 600 até 16.000. A v0 e a v1 sobem de 0,030 para 0,040 entre n = 200 e 2.000, e a v6 oscila entre 0,034 e 0,049. Os valores mais altos em n = 100 vêm do custo fixo de cada chamada, que pesa mais quando o algoritmo faz pouco trabalho. As razões não são iguais entre versões porque uma primitiva não custa o mesmo tempo em toda versão; a Etapa 5 discute isso.

![Tempo ÷ f(n) × n: se a f(n) estiver certa, cada linha tende a ficar parada.](../resultados/etapa-4/grafico-tempo-por-f-x-n.png)

## Ganho total

O maior n que a v0 e a v6 rodaram é **n = 2.000**.

- **Medido:** v0 = 268.815.000 ns e v6 = 568,7 ns por chamada. A v6 foi **472.681 vezes mais rápida** que a v0.
- **Pela f(n):** 6.698.683.005 / 15.999 = **418.694 vezes menos primitivas**.

O ganho medido passou da razão das f(n) em 13%. A Etapa 5 explica a diferença. [Ganho calculado pelo programa](../resultados/etapa-4/ganho-total.csv)

Um programa em Python (`scripts/validar_resultados.py`) relê os arquivos gravados e confere tudo de novo: as 1.065 medidas, as 71 medianas, as f(n), as razões, o ganho e as 231 contagens. [Saída da validação](../resultados/etapa-4/validacao.txt)
