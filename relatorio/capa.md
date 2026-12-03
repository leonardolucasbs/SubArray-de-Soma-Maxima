# maxSub — Subarray de soma máxima

**Complexidade de Algoritmos · Projeto prático: análise e refatoração de algoritmos clássicos**  
Prof. Dr. Leonardo Angelo · Ciência da Computação · 2026.2  
**Tema 6 · Subarray de soma máxima** (★★☆, da classe Θ(n³) até Θ(n))

**Grupo**  
Leonardo Lucas de Brito Silva – RGM: 38061805  
Lucca de Sena Barbosa – RGM: 383107238  
Cauã Augusto Machado de Negreiros – RGM: 38363194  
Turma 6 A · Noturno

Partimos do código clássico do anexo do tema 6 (a versão 0), analisamos com f(n), O, Ω e Θ, fizemos seis refatorações cumulativas que diminuem a f(n) a cada passo, provamos que todas dão a mesma saída da v0 e medimos o tempo de execução das sete versões em Java.

| Versão | O que muda | f(n) | Classe |
| --- | --- | --- | --- |
| v0 | código do anexo | (5n³ + 48n² + 49n + 30)/6 | Θ(n³) |
| v1 | j começa em i | (5n³ + 36n² + 55n + 30)/6 | Θ(n³) |
| v2 | soma acumulada | (7n² + 17n + 10)/2 | Θ(n²) |
| v3 | primeira volta do j fora do laço | (7n² + 11n + 10)/2 | Θ(n²) |
| v4 | menor prefixo (troca de estratégia 1) | 11n − 1 | Θ(n) |
| v5 | Kadane (troca de estratégia 2) | 9n | Θ(n) |
| v6 | Kadane com if/else | 8n − 1 | Θ(n) |

## Organização do relatório

O relatório segue a ordem da seção 6 do enunciado:

1. **Etapa 1 — Análise da v0:** contagem linha por linha, f(n) do pior e do melhor caso, prova de Θ(n³) com c₁, c₂ e n₀, tabela e gráfico.
2. **Etapa 2 — Refatorações:** uma seção por versão, com antes e depois, o que mudou, por que a saída continua a mesma, nova f(n), primitivas a menos em n = 1.000 e classe Θ; no fim, a tabela de evolução.
3. **Etapa 3 — Testes de correção:** comparação automática de todas as versões com a v0 em 4.925 entradas, incluindo os casos de borda.
4. **Etapa 4 — Experimento:** contador de primitivas batendo com a f(n), tempos com mediana, os dois gráficos pedidos e o ganho total.
5. **Etapa 5 — Conclusão:** a refatoração que mais rendeu, as que mudaram a classe e as diferenças entre teoria e medição.

O código (as sete versões, o teste de equivalência, o contador e o programa do experimento) e as instruções para rodar estão no `README.md` do repositório.
