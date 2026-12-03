# Checklist do enunciado · maxSub

Conferência item a item com o enunciado oficial, [`docs/enunciado.pdf`](enunciado.pdf). Os caminhos são relativos à raiz do repositório.

## Seção 1 e anexo do tema 6

| Requisito | Status | Onde | Evidência |
| --- | --- | --- | --- |
| A v0 é o código do anexo, sem começar de outro código | atendido | `src/Versoes.java` (v0), Etapa 1 | Mesmas instruções do anexo, linha a linha; só muda a sintaxe Java do parâmetro (`int[] v`) |
| Entrada de pior caso do anexo: vetor aleatório entre −100 e 100 | atendido | `src/Entradas.java`, Etapa 4 | `Random(2026 + n)`, valores em [−100, 100] |
| Tamanhos sugeridos: 100 a 2.000 | atendido | `src/Experimento.java` | 100, 200, 400, 600, 800, 1.000, 1.500, 2.000 (mais 4.000 a 16.000 sem as cúbicas) |

## Seção 2 · Etapa 1 — Analisar a v0

| Requisito | Status | Onde | Evidência |
| --- | --- | --- | --- |
| Contar as primitivas linha por linha (regras da seção 4) | atendido | `relatorio/etapa-1-analisar-a-versao-0.md` | Tabela Linha / Código / Primitivas × vezes / Total |
| f(n) do pior caso | atendido | Etapa 1 | (5n³ + 48n² + 49n + 30)/6; f(1.000) = 841.341.505 |
| Melhor caso, se diferente | atendido | Etapa 1 | (5n³ + 45n² + 46n + 30)/6; f(1.000) = 840.841.005 |
| Prova de Θ com c₁, c₂ e n₀ | atendido | Etapa 1 | g = n³, c₁ = 1/2, c₂ = 2, n₀ = 8, com a desigualdade provada para todo n ≥ 8 |
| Tabela c₁·g(n) \| f(n) \| c₂·g(n) | atendido | Etapa 1 | n = 1, 5, 7, 8, 9, 20, 50 e 1.000 |
| Gráfico das três curvas | atendido | `resultados/etapa-1/grafico-theta-v0.png` | c₁·g(n), f(n) e c₂·g(n), com n₀ marcado |

## Seção 2 · Etapa 2 — Refatorar (mínimo de 6 versões)

| Requisito | Status | Onde | Evidência |
| --- | --- | --- | --- |
| Refatorações cumulativas v0 → v6 | atendido | `src/Versoes.java`, Etapa 2 | Cada versão parte do código da anterior |
| Trecho antes e depois | atendido | Etapa 2 | Uma seção por versão |
| O que mudou e por que o resultado continua o mesmo | atendido | Etapa 2 | Parágrafos "O que mudou" e "Por que o resultado continua o mesmo" em cada seção |
| Nova f(n), contada linha por linha | atendido | Etapa 2 | Tabela linha por linha em cada versão |
| Diferença para a anterior em n = 1.000 | atendido | Etapa 2 | 1.999.000; 835.834.000; 3.000; 3.494.506; 1.999; 1.001 |
| Classe Θ de cada versão | atendido | Etapa 2 | c₁, c₂, n₀ e tabela c₁·g \| f \| c₂·g em cada versão |
| Tabela de evolução: versão \| o que mudou \| f(n) \| classe Θ \| f(1.000) | atendido | Etapa 2 | Com essas colunas, mais "a menos que a anterior" |

## Seção 2 · Etapa 3 — Provar que continua certo

| Requisito | Status | Onde | Evidência |
| --- | --- | --- | --- |
| Teste automático comparando cada versão com a v0 | atendido | `src/TesteEquivalencia.java` | Termina com erro se alguma versão divergir |
| Pelo menos 1.000 entradas aleatórias | atendido | idem | 1.000 aleatórias com semente fixa, mais 3.905 exaustivas |
| Casos de borda: 1 elemento, todos iguais, já ordenado, ordem inversa, negativos | atendido | idem, Etapa 3 | 20 casos dirigidos; tabela que liga cada caso pedido às entradas usadas |
| Resultado | atendido | `resultados/etapa-3/teste-equivalencia.txt` | 4.925 entradas, 29.550 comparações, nenhuma divergência |

## Seção 2 · Etapa 4 — Medir de verdade

| Requisito | Status | Onde | Evidência |
| --- | --- | --- | --- |
| Todas as versões na mesma linguagem | atendido | `src/Versoes.java` | Java |
| Pelo menos 8 tamanhos de n e 5 repetições, com mediana | atendido | `src/Experimento.java`, `resultados/etapa-4/tempos-medianas.csv` | 8 tamanhos com as sete versões (11 no total) e 15 repetições; mediana |
| Contador de primitivas no código | atendido | `src/VersoesContadas.java`, `src/Contador.java` | Uma variável que soma 1 a cada primitiva, comentada linha por linha |
| Mostrar que o contador bate com a f(n) de cada versão | atendido | `resultados/etapa-4/contador-primitivas.csv`, Etapa 4, `src/TesteContador.java` | executadas + folga dos `if` = f(n) em 231 de 231 contagens (e em 4.473 no teste); executadas = f(n) nas entradas de pior caso de v4, v5 e v6 |
| Gráfico tempo × n, todas as versões no mesmo plano | atendido | `resultados/etapa-4/grafico-tempo-x-n.png` | Sete versões, escala log |
| Gráfico tempo ÷ f(n) × n | atendido | `resultados/etapa-4/grafico-tempo-por-f-x-n.png` | Razão praticamente parada em cada versão |
| Ganho total da v6 sobre a v0 no maior n comum | atendido | `resultados/etapa-4/ganho-total.csv`, Etapa 4 | n = 2.000: 472.681× medido, 418.694× pela f(n) |

## Seção 2 · Etapa 5 — Concluir

| Requisito | Status | Onde | Evidência |
| --- | --- | --- | --- |
| Qual refatoração rendeu mais e por quê | atendido | `relatorio/etapa-5-concluir.md` | v2 (650× em n = 2.000), depois v4 (401×) |
| Alguma mudou a classe, ou só constantes | atendido | Etapa 5 | v2 e v4 mudaram a classe; v1, v3, v5 e v6 só constantes |
| Onde medição e teoria discordaram e a explicação do grupo | atendido | Etapa 5, `resultados/etapa-5-sem-cmov/` | v5 mais lenta que v4 explicada por cmov do JIT e verificada desligando o cmov; ganho total acima da razão das f(n) explicado pela folga do pior caso; custo diferente por primitiva; cache sem efeito; uma hipótese em aberto, identificada como tal |

## Seção 3 — Regras do jogo

| Requisito | Status | Onde | Evidência |
| --- | --- | --- | --- |
| Toda refatoração diminui a f(n) e mantém a saída | atendido | Etapas 2 e 3, `src/TesteContador.java` | As seis diferenças são positivas para todo n ≥ 1 (conferido de n = 1 a 1.000 no teste) |
| Pelo menos 4 melhorias do próprio algoritmo | atendido | Etapa 2, "Tipo de cada refatoração" | v1, v2, v3 e v6 |
| No máximo 2 trocas de estratégia, justificadas | atendido | Etapa 2, seções v4 e v5 | v4 (somas de prefixo) e v5 (Kadane), cada uma com "Justificativa da troca" |
| Versão que diverge da v0 não conta | atendido | Etapa 3 | Nenhuma divergiu |
| Todo integrante sabe explicar qualquer versão | preparado | `apresentacao/roteiro-da-apresentacao.md` | Tabela de uma frase por versão para as perguntas |

## Seção 4 — Regras de contagem

| Regra | Como foi aplicada |
| --- | --- |
| Atribuição, operação aritmética, comparação, incremento e acesso a vetor custam 1 | Todas as tabelas linha por linha e o contador |
| O teste do laço roda uma vez a mais que as voltas | Ex.: `i < n` conta n + 1; laços que começam em 1 contam n |
| No `if`, contar o pior caso | Corpo de todo `if` que depende dos dados contado como sempre executado; no if/else da v6, o ramo mais caro. O `if (j >= i)` da v0 depende só dos índices e entra em P pares para qualquer vetor |
| `return` custa 1 mais as contas da expressão | `return melhor` custa 1 |
| Laços triangulares fecham com n(n + 1)/2 | P = n(n + 1)/2, Q = n(n − 1)/2 e S = n(n + 1)(n + 2)/6, deduzidas na Etapa 1 e na v3 |
| Funções de biblioteca | Nenhuma é usada nos algoritmos |

## Seção 5 — Como medir o tempo

| Requisito | Status | Evidência |
| --- | --- | --- |
| Java: `System.nanoTime()` com aquecimento da JVM | atendido | Aquecimento global em n = 128 e 3 lotes por versão e tamanho antes de medir |
| Medir só o algoritmo | atendido | Geração da entrada, contagem e gravação fora do cronômetro |
| Mesma máquina, mesma entrada e mesmas opções para todas as versões | atendido | Uma JVM, um vetor por n compartilhado pelas sete versões |
| Anotar processador, memória, sistema e linguagem | atendido | `resultados/etapa-4/maquina.txt` e tabela da Etapa 4 |
| Parar a v0 no maior n viável | atendido | v0 e v1 até 2.000 (0,27 s por chamada), as demais até 16.000 |

## Seção 6 — O que entregar

| Entregável | Status | Onde |
| --- | --- | --- |
| Relatório em PDF com as 5 etapas, nesta ordem | atendido | `relatorio/relatorio-tema-6-subarray-de-soma-maxima.pdf` (capa, Etapas 1 a 5), gerado por `scripts/gerar_relatorio_pdf.py` |
| Código: v0 a v6, teste de equivalência, programa do experimento e README | atendido | `src/`, `README.md` |
| Apresentação de até 10 minutos: v0, as duas refatorações que mais renderam e o gráfico de tempo | roteiro pronto | `apresentacao/roteiro-da-apresentacao.md` (9 min 30 s: v0, v2, v4 e tempo × n) |

[Relatório](../relatorio/relatorio-tema-6-subarray-de-soma-maxima.pdf) · [Como rodar](../README.md) · [Registro das alterações](registro-de-alteracoes.md)
