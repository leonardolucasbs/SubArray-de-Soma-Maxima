# Registro das alterações do projeto

Este arquivo registra o que mudou no projeto e por quê. Não faz parte do relatório entregue.

## Reorganização dos arquivos (2 de dezembro de 2026)

Os documentos estavam espalhados entre a raiz e `maxsub-projeto (3)/projeto/`, com cópias e nomes que não diziam o que eram. Tudo foi para uma estrutura única, com os nomes das etapas iguais aos títulos do enunciado e as saídas separadas por etapa. O texto do relatório e as medições não mudaram; só os caminhos citados nele.

| Antes | Agora |
| --- | --- |
| `maxsub-projeto (3)/projeto/src/` | `src/` |
| `relatorio/etapa1-analise-v0.md`, `etapa2-refatoracoes.md`, `etapa3-testes.md`, `etapa4-experimento.md`, `etapa5-conclusao.md` | `relatorio/etapa-1-analisar-a-versao-0.md`, `etapa-2-refatorar.md`, `etapa-3-provar-que-continua-certo.md`, `etapa-4-medir-de-verdade.md`, `etapa-5-concluir.md` |
| `relatorio/relatorio-final.pdf` | `relatorio/relatorio-tema-6-subarray-de-soma-maxima.pdf` |
| `relatorio/roteiro-apresentacao.md` | `apresentacao/roteiro-da-apresentacao.md` |
| `graficos.py`, `validar_resultados.py`, `gerar_pdf.py` | `scripts/gerar_graficos.py`, `scripts/validar_resultados.py`, `scripts/gerar_relatorio_pdf.py` |
| `resultados/theta_v0.png` | `resultados/etapa-1/grafico-theta-v0.png` |
| `resultados/teste_equivalencia.txt`, `teste_contador.txt` | `resultados/etapa-3/teste-equivalencia.txt`, `teste-contador.txt` |
| `resultados/contador.csv`, `tempos.csv`, `medicoes.csv`, `ganho.csv` | `resultados/etapa-4/contador-primitivas.csv`, `tempos-medianas.csv`, `tempos-todas-medicoes.csv`, `ganho-total.csv` |
| `resultados/tempo_x_n.png`, `razao_x_n.png` | `resultados/etapa-4/grafico-tempo-x-n.png`, `grafico-tempo-por-f-x-n.png` |
| `resultados/maquina.txt`, `validacao.txt` | `resultados/etapa-4/`, com os mesmos nomes |
| `resultados/sem-cmov/` | `resultados/etapa-5-sem-cmov/`, com os mesmos nomes da Etapa 4 |
| `Projeto-Complexidade-Algoritmos-Classicos.pdf` | `docs/enunciado.pdf` |
| `CHECKLIST.md` | `docs/checklist-do-enunciado.md` |
| `relatorio/refatoracoes.md` | `docs/registro-de-alteracoes.md` (este arquivo) |
| `historico/` | `docs/historico/` |
| `MaxSub.java` (cópia avulsa das sete versões com um teste rápido) | `docs/historico/MaxSub-versao-avulsa.java` |
| `maxSub_versoes_codigo (3).md` | `docs/historico/versoes-codigo-anterior.md` |

**Removidos**, por serem cópias ou só apontarem para outros arquivos:

- `maxSub_complexidade.pdf`: cópia idêntica do PDF do relatório;
- `maxSub_complexidade (2).md` e `maxSub_versoes (4).md`: só os nomes do grupo e links;
- `relatorio/relatorio-final.md`: a capa e as etapas coladas num arquivo só (o gerador do PDF agora lê as partes direto);
- o `README.md` do projeto: o conteúdo foi para o README da raiz, que agora explica a estrutura e como rodar passo a passo.

**Código.**

- `Experimento` grava por padrão em `resultados/etapa-4/`, com os nomes novos.
- `TesteEquivalencia` e `TesteContador` gravam a própria saída em `resultados/etapa-3/` em UTF-8, pela classe nova `Saida`. Não é mais preciso redirecionar a saída nem ajustar a codificação do terminal.
- `validar_resultados.py` grava `validacao.txt` na pasta que conferiu.
- Os três scripts Python foram para `scripts/`. O gerador do PDF ganhou o nome do arquivo final.
- Um `.gitignore` novo ignora `out/`.

**Verificação.** Os dois testes rodaram de novo com o mesmo resultado (4.925 entradas e 4.473 comparações). O validador passou nas duas pastas de resultados. Os gráficos e o PDF foram gerados de novo. O experimento rodou numa pasta temporária só para conferir os caminhos; os resultados do relatório continuam os da execução registrada.

## Alinhamento com o enunciado oficial (2 de dezembro de 2026)

A revisão anterior foi feita sem o PDF do enunciado no repositório. Com `Projeto-Complexidade-Algoritmos-Classicos.pdf` disponível, cada exigência foi conferida (ver [checklist do enunciado](checklist-do-enunciado.md)). A v0 em `src/Versoes.java` tem as mesmas instruções do anexo do tema 6, e os corpos das sete versões não mudaram.

| O que o enunciado pede | Como estava | O que mudou |
| --- | --- | --- |
| Contador "bate com a f(n)" (Etapa 4) | O contador só somava o que executou; `contador.csv` marcava igualdade com o limite em 17 de 105 linhas | `Contador` ganhou a variável `folga`, que soma os corpos de `if` que o pior caso conta mas que não rodaram (regra da seção 4). `VersoesContadas` registra a folga no `else` de cada `if`. Agora executadas + folga = f(n) em toda entrada, conferido em `TesteContador` (4.473 casos) e no experimento (231 contagens). A contagem exata pelo oráculo continua sendo conferida. |
| Contador nos tamanhos do experimento | n = 1, 2, 10, 100 e 300 | n = 1, 2, 10 e os oito tamanhos do cronômetro (100 a 2.000), com o mesmo vetor aleatório do cronômetro |
| Prova de Θ com c₁, c₂ e n₀; tabela c₁·g(n) \| f(n) \| c₂·g(n) | Constantes chamadas α e β (c1, c2… eram IDs de primitivas) | Constantes renomeadas para c₁ e c₂; tabela com essas colunas em todas as versões; legenda do gráfico com c₁·g(n) e c₂·g(n) |
| Contagem linha por linha | Tabelas por primitiva | Tabelas por linha de código (Linha / Código / Primitivas × vezes / Total), com o código numerado |
| Por versão: antes e depois, o que mudou, por que continua igual, nova f(n), diferença em n = 1.000, classe | Conteúdo presente, mas em texto corrido | Cada versão com esses itens separados; tipo de cada refatoração (4 melhorias, 2 trocas) e justificativa das trocas explícitos |
| Tabela de evolução: versão \| o que mudou \| f(n) \| classe Θ \| f(1.000) | Faltava a coluna "o que mudou" | Tabela com as colunas pedidas |
| Etapa 5: "qual a explicação de vocês" | Só hipóteses (JIT, cache, desvios) sem posição | Respostas diretas às duas perguntas e uma explicação para cada divergência. A principal, v5 mais lenta que v4, foi verificada rodando o experimento com o cmov do JIT desligado (`resultados/sem-cmov/`) |
| Gráfico tempo ÷ f(n): "essa razão tende a ficar parada" | A execução anterior media um tamanho de cada vez e todas as versões deram um degrau em n = 1.500 (mudança de estado da máquina no meio da execução) | O experimento intercala os tamanhos: cada rodada passa por todos os n e todas as versões. As razões ficaram estáveis |
| Apresentação: v0, as duas refatorações que mais renderam e o gráfico de tempo | O roteiro passava por todas as versões | Roteiro centrado em v0, v2, v4 e tempo × n, com uma tabela de apoio para perguntas sobre as outras versões |
| README dizendo como rodar | O README da raiz mostrava a f(n) antiga, 5n³ + 8n² + 4n + 5 | README da raiz refeito como índice; README do projeto com o mapa dos entregáveis e todos os comandos |

**Experimento refeito.** As medições foram refeitas com o código final, na máquina atual (AMD Ryzen 5 7600, 31,2 GiB de RAM visível, Windows 11, Java 25.0.1). A execução anterior (Intel i5-13420H, Java 25.0.5) foi substituída; todos os números do relatório são da nova execução. Ganho total em n = 2.000: 472.681× medido, 418.694× pela f(n).

**Arquivos alterados.** `src/Contador.java`, `src/VersoesContadas.java`, `src/TesteContador.java`, `src/Experimento.java` (contador nos tamanhos do cronômetro, ordem intercalada, pasta de saída opcional), `validar_resultados.py` (novas colunas e pasta opcional), `graficos.py` (legendas c₁, c₂), as cinco etapas, `roteiro-apresentacao.md`, `README.md`, `CHECKLIST.md` e o `README.md` da raiz. **Criados:** `relatorio/capa.md`, `gerar_pdf.py` (monta `relatorio-final.md` e gera o PDF com Edge ou Chrome; o PDF anterior tinha sido gerado por um script que não ficou no repositório) e `resultados/sem-cmov/`. O PDF anterior do relatório foi guardado em `historico/relatorio-anterior.pdf` na raiz, e `maxSub_complexidade.pdf` na raiz passou a ser uma cópia do relatório novo.

**Não mudou.** Os corpos das sete versões, as f(n), as provas de Θ (só a notação), `Custos.java`, `ContagemExata.java`, `TesteEquivalencia.java` e `Entradas.java`.

## Revisão anterior

A revisão anterior corrigiu a análise original, que contava o laço do k como n voltas em todo par (i, j) e chegava a 5n³ + 8n² + 4n + 5 para a v0. A contagem passou a usar as somas triangulares P = n(n + 1)/2 e S = n(n + 1)(n + 2)/6, o que dá (5n³ + 48n² + 49n + 30)/6 para a v0 e (5n³ + 36n² + 55n + 30)/6 para a v1. As f(n) de v2 a v6 foram confirmadas. Essa revisão também criou o oráculo `ContagemExata.java`, o `TesteContador.java`, a enumeração exaustiva no teste de equivalência, o diagnóstico de overflow, o `validar_resultados.py` e o registro da máquina. O material da análise original está em `historico/`, na raiz do repositório.
