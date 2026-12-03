# Subarray de soma máxima

**Complexidade de Algoritmos · Projeto prático "Análise e refatoração de algoritmos clássicos" · Tema 6**  
Prof. Dr. Leonardo Angelo · Ciência da Computação · 2026.2

Grupo (Turma 6 A · Noturno): Leonardo Lucas de Brito Silva, Lucca de Sena Barbosa e Cauã Augusto Machado de Negreiros.

O algoritmo devolve a maior soma de um trecho contíguo e não vazio do vetor. Em `[-2, 3, -1, 4, -5]` a resposta é 6, a soma de `[3, -1, 4]`.

Partindo do código do anexo do tema 6 (v0, Θ(n³)), o projeto faz quatro coisas:

- conta a f(n) linha por linha;
- faz seis refatorações cumulativas até chegar a Θ(n);
- prova que todas as versões dão a mesma saída da v0;
- mede o tempo das sete versões em Java.

Em n = 2.000, a v6 foi 472.681 vezes mais rápida que a v0.

| Versão | O que muda | f(n) | Classe | f(1.000) |
| --- | --- | --- | --- | --- |
| v0 | código do anexo do tema 6 | (5n³ + 48n² + 49n + 30)/6 | Θ(n³) | 841.341.505 |
| v1 | j começa em i, sai o `if (j >= i)` | (5n³ + 36n² + 55n + 30)/6 | Θ(n³) | 839.342.505 |
| v2 | soma acumulada, sai o laço do k | (7n² + 17n + 10)/2 | Θ(n²) | 3.508.505 |
| v3 | primeira volta do j fora do laço | (7n² + 11n + 10)/2 | Θ(n²) | 3.505.505 |
| v4 | menor prefixo, sai o laço do i (troca de estratégia 1) | 11n − 1 | Θ(n) | 10.999 |
| v5 | Kadane (troca de estratégia 2) | 9n | Θ(n) | 9.000 |
| v6 | Kadane com if/else, saem os cortes em zero | 8n − 1 | Θ(n) | 7.999 |

## Entregáveis

Os três itens pedidos na seção 6 do enunciado:

| Entregável | Onde está |
| --- | --- |
| Relatório em PDF com as 5 etapas, nesta ordem | [`relatorio/relatorio-tema-6-subarray-de-soma-maxima.pdf`](relatorio/relatorio-tema-6-subarray-de-soma-maxima.pdf) |
| Código: as versões v0 a v6, o teste de equivalência, o programa do experimento e um README dizendo como rodar | [`src/`](src/) e este README |
| Apresentação de até 10 minutos | [`apresentacao/roteiro-da-apresentacao.md`](apresentacao/roteiro-da-apresentacao.md) |

O [checklist do enunciado](docs/checklist-do-enunciado.md) liga cada exigência do enunciado ao arquivo que a atende.

## Estrutura

```text
├── README.md                          este arquivo: visão geral e como rodar
├── relatorio/                         o relatório: o PDF e os textos de que ele é gerado
│   ├── relatorio-tema-6-subarray-de-soma-maxima.pdf
│   ├── capa.md
│   ├── etapa-1-analisar-a-versao-0.md
│   ├── etapa-2-refatorar.md
│   ├── etapa-3-provar-que-continua-certo.md
│   ├── etapa-4-medir-de-verdade.md
│   └── etapa-5-concluir.md
├── src/                               o código, em Java
│   ├── Versoes.java                   as sete versões, v0 a v6
│   ├── TesteEquivalencia.java         Etapa 3: cada versão contra a v0
│   ├── Experimento.java               Etapa 4: contador de primitivas e tempos
│   ├── VersoesContadas.java           as sete versões com o contador, comentadas linha por linha
│   ├── Contador.java                  o contador de primitivas
│   ├── TesteContador.java             confere o contador contra o oráculo e contra a f(n)
│   ├── ContagemExata.java             oráculo: conta as primitivas sem usar o contador
│   ├── Custos.java                    a f(n) de cada versão
│   ├── Versao.java                    liga cada versão ao seu método, à versão contada e à f(n)
│   ├── Entradas.java                  gera os vetores de entrada
│   └── Saida.java                     mostra a saída dos testes e a grava em resultados/
├── apresentacao/
│   └── roteiro-da-apresentacao.md     roteiro de 9 min 30 s: v0, v2, v4 e o gráfico tempo × n
├── resultados/                        o que os programas gravam, separado por etapa
│   ├── etapa-1/                       grafico-theta-v0.png
│   ├── etapa-3/                       teste-equivalencia.txt, teste-contador.txt
│   ├── etapa-4/                       CSVs do contador e dos tempos, maquina.txt, validacao.txt e os dois gráficos
│   └── etapa-5-sem-cmov/              o experimento repetido sem cmov (diagnóstico da Etapa 5)
├── scripts/                           Python
│   ├── validar_resultados.py          reconfere os CSVs do experimento
│   ├── gerar_graficos.py              desenha os três gráficos
│   └── gerar_relatorio_pdf.py         junta capa e etapas e gera o PDF
└── docs/
    ├── enunciado.pdf                  enunciado oficial do projeto
    ├── checklist-do-enunciado.md      cada exigência e onde ela é atendida
    ├── registro-de-alteracoes.md      o que mudou no projeto e por quê
    └── historico/                     versões antigas da análise; não valem mais
```

O conteúdo do relatório fica nos arquivos `.md` de `relatorio/`, um por etapa. O PDF é gerado a partir deles: para mudar o relatório, edite esses arquivos e gere o PDF de novo (passo 5).

## Como rodar

### Requisitos

- **JDK 17 ou mais novo.** Confira com `javac -version`.
- **Python 3.10 ou mais novo**, só para os passos 4 e 5.
- **Microsoft Edge ou Google Chrome**, só para gerar o PDF.

Todos os comandos rodam **na raiz do repositório** (a pasta deste README). Eles são os mesmos no PowerShell, no Prompt de Comando, no Git Bash e nos terminais do Linux e do macOS. No Linux e no macOS, troque `python` por `python3`.

### 1. Compilar

```sh
javac -encoding UTF-8 -d out src/*.java
```

As classes vão para `out/`, que não é versionada.

### 2. Etapa 3: provar que continua certo

```sh
java -cp out TesteEquivalencia
java -cp out TesteContador
```

O `TesteEquivalencia` compara a v1 até a v6 com a v0 em 4.925 entradas: 20 casos de borda, 1.000 vetores aleatórios e todos os vetores de 1 a 5 elementos com valores de −2 a 2. O `TesteContador` confere o contador de primitivas de cada versão contra o oráculo e contra a f(n). Cada um leva poucos segundos e termina assim:

```text
OK: v1 a v6 deram a mesma saída da v0 em 4925 casos (20 dirigidos + 1000 aleatórios + 3905 exaustivos)
...
OK: executadas + folga dos ifs = f(n) nas mesmas 4473 comparações.
```

Se alguma verificação falhar, o programa termina com erro. A saída de cada teste também é gravada em `resultados/etapa-3/`.

### 3. Etapa 4: medir de verdade

```sh
java -cp out Experimento
```

Leva cerca de **30 segundos**. O programa faz três coisas:

1. Roda o contador de primitivas das sete versões e confere se ele bate com a f(n).
2. Mede o tempo das versões em 11 tamanhos, de n = 100 a 16.000, com 15 repetições cada. A v0 e a v1 só rodam até n = 2.000.
3. Grava os resultados em `resultados/etapa-4/`:

| Arquivo | Conteúdo |
| --- | --- |
| `contador-primitivas.csv` | contagem de primitivas por versão, entrada e n, comparada com a f(n) |
| `tempos-medianas.csv` | mediana das 15 repetições por versão e n |
| `tempos-todas-medicoes.csv` | todas as medidas individuais |
| `ganho-total.csv` | ganho da v6 sobre a v0 no maior n comum |
| `maquina.txt` | sistema, memória, JVM e protocolo da execução |

Rodar de novo **substitui** os resultados usados no relatório. Os tempos mudam de máquina para máquina.

O relatório usa uma execução em Java 25.0.1 (Oracle), num AMD Ryzen 5 7600 com Windows 11.

### 4. Conferir os resultados

```sh
python scripts/validar_resultados.py
```

O script usa só a biblioteca padrão. Ele relê os CSVs de `resultados/etapa-4/` e recalcula tudo: medianas, f(n), razões, ganho e contagens. O resultado é gravado em `resultados/etapa-4/validacao.txt`. Para conferir outra pasta, passe o caminho dela: `python scripts/validar_resultados.py resultados/etapa-5-sem-cmov`.

### 5. Gráficos e PDF do relatório

```sh
python -m pip install matplotlib markdown
python scripts/gerar_graficos.py
python scripts/gerar_relatorio_pdf.py
```

O `gerar_graficos.py` desenha três gráficos:

- `resultados/etapa-1/grafico-theta-v0.png`: a prova de Θ da v0;
- `resultados/etapa-4/grafico-tempo-x-n.png`: tempo × n;
- `resultados/etapa-4/grafico-tempo-por-f-x-n.png`: tempo ÷ f(n) × n.

O `gerar_relatorio_pdf.py` junta a capa e as cinco etapas, nesta ordem, e grava `relatorio/relatorio-tema-6-subarray-de-soma-maxima.pdf`. Ele usa o Edge ou o Chrome em modo headless.

Os gráficos do relatório foram gerados com Python 3.12 e Matplotlib 3.11.2.

## Limites

- O vetor precisa ter pelo menos um elemento.
- As somas precisam caber em `int`. Fora disso, as versões podem divergir por estouro. O teste de equivalência mostra um exemplo, à parte.
- A f(n) segue as regras de contagem da seção 4 do enunciado e conta o pior caso de cada `if`.
- Os tempos vêm de uma máquina e uma JVM, com um vetor aleatório por tamanho.
