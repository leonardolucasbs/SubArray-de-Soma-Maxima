# maxSub — Subarray de soma máxima

**Complexidade de Algoritmos · Tema 6**  
Professor Leonardo Angelo  
Leonardo Lucas de Brito Silva – RGM: 38061805  
Lucca de Sena Barbosa – RGM: 38367238  
Cauã Augusto Machado de Negreiros – RGM: 38363194  
Turma 6 A · Noturno  
Execução experimental de 2 de dezembro de 2026

O trabalho acompanha sete implementações Java do mesmo problema. A soma acumulada elimina o laço cúbico e o menor prefixo elimina a enumeração quadrática. A instrumentação permite comparar a contagem efetiva com a análise linha por linha. A medição de tempo usa o código sem contador.

[Relatório em PDF](relatorio/relatorio-final.pdf) · [Checklist de conformidade](CHECKLIST.md)

## Visão geral das implementações

| Versão | Cálculo | Classe |
| --- | --- | --- |
| v0 | Três laços, guarda j ≥ i e soma de cada intervalo do zero | Θ(n³) |
| v1 | j começa em i | Θ(n³) |
| v2 | Estende a soma anterior para o próximo final j | Θ(n²) |
| v3 | Trata o primeiro elemento de cada início antes do laço interno | Θ(n²) |
| v4 | Mantém o prefixo corrente e o menor prefixo anterior | Θ(n) |
| v5 | Kadane com corte da contribuição negativa após comparar a soma | Θ(n) |
| v6 | Kadane decide entre estender e recomeçar antes de atualizar a soma | Θ(n) |

## Estrutura

- `src/Versoes.java` contém o código canônico. `VersoesContadas.java` espelha os sete métodos. `Contador.java`, `Custos.java` e `ContagemExata.java` implementam a instrumentação, os limites e o oráculo independente.
- `src/Versao.java` associa métodos, limites e classes. `Entradas.java` gera os vetores. As entradas executáveis são `TesteEquivalencia`, `TesteContador` e `Experimento`.
- `resultados/` contém os logs dos dois testes, o ambiente, quatro CSVs, a validação e três gráficos. `medicoes.csv` guarda cada lote, `tempos.csv` as medianas, `ganho.csv` as duas razões e `contador.csv` as contagens por perfil.
- `relatorio/` contém as cinco etapas, o consolidado em Markdown e PDF, o relatório técnico e o roteiro de apresentação. [Alterações](relatorio/refatoracoes.md) · [Roteiro de até dez minutos](relatorio/roteiro-apresentacao.md)

## Como executar o projeto

Requer JDK 17 ou superior e Python 3 com Matplotlib para os gráficos. A validação dos CSVs usa apenas a biblioteca padrão do Python. A execução registrada usou JDK 25 e Python 3.15 com Matplotlib 3.11.2. Abra um terminal na pasta que contém este README. Para instalar a dependência gráfica em seu ambiente Python, use `python3 -m pip install matplotlib`. No Windows, `python` pode substituir `python3`.

### Compilação, testes, experimento e gráficos

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out TesteEquivalencia
java -cp out TesteContador
java -cp out Experimento
python3 validar_resultados.py
python3 graficos.py
```

Para salvar novamente a saída real dos testes, redirecione as duas chamadas Java para `resultados/teste_equivalencia.txt` e `resultados/teste_contador.txt`, respectivamente. Em Bash, por exemplo, `java -cp out TesteContador > resultados/teste_contador.txt`. Cada teste encerra com erro se alguma verificação falhar. No PowerShell, se o compilador em uso não expandir o curinga, use `javac -encoding UTF-8 -d out (Get-ChildItem src/*.java).FullName`.

### Registro do ambiente experimental (opcional)

O experimento registra automaticamente a data, o SO, a RAM física visível, a JVM, suas opções e o protocolo. Para registrar também o nome do processador, o modelo do computador e os núcleos físicos, forneça os valores lidos do sistema nas variáveis opcionais `MAXSUB_PROCESSADOR`, `MAXSUB_MODELO` e `MAXSUB_NUCLEOS_FISICOS` antes de iniciar o Java. A ausência desses dados fica explícita no arquivo. Nesta execução, o PowerShell obteve o modelo do equipamento e do processador do registro. A consulta opcional de núcleos físicos usou o pacote Python psutil já disponível na máquina.

```powershell
$env:MAXSUB_PROCESSADOR = (Get-ItemProperty 'HKLM:\HARDWARE\DESCRIPTION\System\CentralProcessor\0').ProcessorNameString.Trim()
$bios = Get-ItemProperty 'HKLM:\HARDWARE\DESCRIPTION\System\BIOS'
$env:MAXSUB_MODELO = "$($bios.SystemManufacturer) $($bios.SystemProductName)"
$env:MAXSUB_NUCLEOS_FISICOS = python -c "import psutil; print(psutil.cpu_count(logical=False))"
java -cp out Experimento
```

## Organização do relatório

1. Análise da força bruta e prova de Θ(n³).
2. Seis refatorações, equivalência, contagens e redução dos limites.
3. Evidências dos testes de saída e de instrumentação.
4. Ambiente, protocolo, resultados e gráficos de tempo.
5. Conclusão sobre os ganhos e as limitações.

A versão v0 segue o código do Tema 6, na página 10 do enunciado do professor Leonardo Angelo, adaptado para Java. A análise utiliza as regras de contagem da seção 4 e o relatório segue as cinco etapas previstas nas seções 2 e 6.

## Etapa 1 — Análise da v0

O problema pede a maior soma de um **subarray contíguo e não vazio** entre os primeiros n elementos. Em `[-5, -2, -8]` a resposta é −2. Inicializar `melhor` com o primeiro elemento garante uma resposta válida mesmo quando todas as somas são negativas.

### Código original em Java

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

### Frequências das primitivas

Cada acesso ao vetor, atribuição, operação aritmética, comparação, incremento e retorno custa uma unidade. Ler uma variável simples já usada na expressão não introduz uma nova primitiva neste modelo. A chamada ao método e a instrumentação ficam fora da contagem. Um laço com t iterações faz t + 1 testes. Os símbolos c1, c2, … identificam as primitivas da tabela. Usaremos α e β para as constantes da prova de Θ.

| ID | Primitiva | Frequência |
| --- | --- | --- |
| c1 | Acesso a v[0] | 1 |
| c2 | Atribuição a melhor | 1 |
| c3 | i = 0 | 1 |
| c4 | i < n | n + 1 |
| c5 | i++ | n |
| c6 | j = 0 | n |
| c7 | j < n | n² + n |
| c8 | j++ | n² |
| c9 | j ≥ i | n² |
| c10 | soma = 0 | P |
| c11 | k = i | P |
| c12 | k ≤ j | S + P |
| c13 | k++ | S |
| c14 | Acesso a v[k] | S |
| c15 | Adição a soma | S |
| c16 | Atribuição a soma | S |
| c17 | soma > melhor | P |
| c18 | melhor = soma | R(v), limitado por P |
| c19 | return melhor | 1 |

Para cada i de 0 a n − 1, são válidos os finais j de i a n − 1. Logo **P = Σᵢ (n − i) = Σₘ₌₁ⁿ m = n(n + 1)/2**. A comparação `j >= i` depende apenas dos índices. Para n > 1 há n² − P pares inválidos, qualquer que seja o vetor.

No intervalo [i, j], k visita j − i + 1 elementos. Fixando i e escrevendo m = n − i, os comprimentos visitados são 1, 2, …, m. Assim **S = Σᵢ Σⱼ₌ᵢⁿ⁻¹ (j − i + 1) = Σₘ₌₁ⁿ m(m + 1)/2**. Pelas somas de quadrados e de inteiros, S = [n(n + 1)(2n + 1)/6 + n(n + 1)/2]/2 = **n(n + 1)(n + 2)/6**. Há um teste final de k para cada um dos P intervalos.

### Soma, melhor caso e limite superior

Se R(v) é o número de recordes estritos de soma depois da inicialização de melhor, a soma da coluna de frequências dá **F0(v) = 5 + 4n + 3n² + 4P + 5S + R(v)**. O grupo 5S reúne teste bem-sucedido, incremento, acesso, adição e atribuição do laço k. O grupo 4P reúne as inicializações de soma e k, o último teste de k e a comparação com melhor.

Pela convenção didática dos ramos, reservamos uma atribuição por comparação de soma. Substituir R por P dá **f0(n) = 5S + 5P + 3n² + 4n + 5 = (5n³ + 48n² + 49n + 30)/6**. O primeiro intervalo é [0, 0] e sua soma já é melhor. Portanto R ≤ P − 1, e o teto didático é estritamente maior que qualquer contagem efetiva da v0 para n ≥ 1.

O mínimo é atingido, por exemplo, em um vetor de zeros. Com R = 0, **f0_melhor(n) = f0(n) − P = (5n³ + 45n² + 46n + 30)/6**. Em n = 1.000, P = 500.500 e S = 167.167.000. O limite é **841.341.505** e o mínimo é **840.841.005** primitivas.

### Demonstração de Θ(n³)

Escolhemos g(n) = n³, α = 1/2, β = 2 e n₀ = 8. Multiplicando a desigualdade inferior por 6, basta mostrar 2n³ + 48n² + 49n + 30 ≥ 0, o que vale para n ≥ 1.

Para o teto, 6[2n³ − f0(n)] = 7n³ − 48n² − 49n − 30. Para todo n ≥ 8, temos 7n − 48 ≥ 8 e 8n − 49 ≥ 15. Segue que

**7n³ − 48n² − 49n − 30 ≥ 8n² − 49n − 30 = n(8n − 49) − 30 ≥ 8·15 − 30 = 90 > 0.**

Logo n³/2 ≤ f0(n) ≤ 2n³ para todo n ≥ 8. O melhor caso também contém (5/6)n³ e os demais coeficientes são positivos. Assim, até a execução que nunca atualiza melhor exige Θ(n³).

| n | n³/2 | f0(n) | 2n³ | Dentro da faixa |
| --- | --- | --- | --- | --- |
| 1 | 0,5 | 22 | 2 | não |
| 5 | 62,5 | 350 | 250 | não |
| 7 | 171,5 | 740 | 686 | não |
| 8 | 256 | 1.009 | 1.024 | sim |
| 9 | 364,5 | 1.334 | 1.458 | sim |
| 20 | 4.000 | 10.035 | 16.000 | sim |
| 50 | 62.500 | 124.580 | 250.000 | sim |

![Gráfico da complexidade da v0](resultados/theta_v0.png)

<!-- Para inserir o gráfico, remova este comentário e substitua o marcador por: ![Limites cúbicos, função da v0 e início da faixa demonstrada em n = 8.](resultados/theta_v0.png) -->

## Etapa 2 — Seis refatorações cumulativas

As versões v1, v2, v3 e v6 são melhorias incrementais. As versões v4 e v5 trocam a estratégia de cálculo. Em todas as tabelas, cada primitiva listada numa mesma linha executa com a frequência da última coluna. Os IDs recomeçam a cada versão. F mede a execução sobre o vetor v e f é o limite didático para o tamanho n.

### v1 — Começar j em i

Os pares com j < i falhavam sempre na guarda da v0. O novo início de j elimina essas iterações e o teste da guarda para todos os pares. Os P intervalos restantes conservam a ordem e seus comprimentos. O trabalho de k continua exatamente igual a S. Por isso as duas funções têm coeficiente cúbico 5/6. A diferença vem das operações quadráticas e lineares.

**Antes · v0**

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

**Depois · v1**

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

#### Contagem da v1

| ID | Primitivas na ordem do código | Frequência de cada uma |
| --- | --- | --- |
| c1–c2 | acesso v[0], atribuição a melhor | 1 |
| c3 | i = 0 | 1 |
| c4 | i < n | n + 1 |
| c5 | i++ | n |
| c6 | j = i | n |
| c7 | j < n | P + n |
| c8 | j++ | P |
| c9 | soma = 0 | P |
| c10 | k = i | P |
| c11 | k ≤ j | S + P |
| c12 | k++ | S |
| c13–c15 | acesso v[k], adição, atribuição a soma | S |
| c16 | soma > melhor | P |
| c17 | melhor = soma | R |
| c18 | retorno | 1 |

A soma dá **F1(v) = 5 + 4n + 6P + 5S + R**. O limite é **f1(n) = 5S + 7P + 4n + 5 = (5n³ + 36n² + 55n + 30)/6**.

Com g = n³, α = 1/2, β = 2 e n₀ = 7, o termo (5/6)n³ já supera o piso. Para n ≥ 7, 6(2n³ − f1) = (7n − 36)n² − 55n − 30 ≥ n(13n − 55) − 30 ≥ 7·36 − 30 > 0. Portanto f1 ∈ Θ(n³).

Em n = 1.000, f1 = 839.342.505. A redução em relação à v0 é de **1.999.000 primitivas** no limite.

### v2 — Reaproveitar a soma do intervalo

Para um início fixo, soma(i, j) = soma(i, j − 1) + v[j]. Partindo de zero, a soma é estendida uma vez por final. A v2 mantém os mesmos começos, finais e comparações da v1. É uma melhoria incremental dentro da mesma enumeração, embora a eliminação de k mude a classe.

**Antes · v1**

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

**Depois · v2**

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

#### Contagem da v2

| ID | Primitivas na ordem do código | Frequência de cada uma |
| --- | --- | --- |
| c1–c2 | acesso v[0], atribuição a melhor | 1 |
| c3 | i = 0 | 1 |
| c4 | i < n | n + 1 |
| c5 | i++ | n |
| c6 | soma = 0 | n |
| c7 | j = i | n |
| c8 | j < n | P + n |
| c9 | j++ | P |
| c10–c12 | acesso v[j], adição, atribuição a soma | P |
| c13 | soma > melhor | P |
| c14 | melhor = soma | R |
| c15 | retorno | 1 |

A soma dá **F2(v) = 5 + 5n + 6P + R**. Substituindo R por P, **f2(n) = 7P + 5n + 5 = (7n² + 17n + 10)/2**.

Com g = n², α = 7/2, β = 9/2 e n₀ = 10, o termo (7/2)n² fornece o piso. O teto equivale a n(2n − 17) ≥ 10. Para todo n ≥ 10, o lado esquerdo vale pelo menos 30. Logo f2 ∈ Θ(n²).

Em n = 1.000, f2 = 3.508.505. A redução em relação à v1 é de **835.834.000 primitivas** no limite.

### v3 — Tratar a diagonal fora do laço

A comparação de v[i] passa a ocorrer antes do laço j. A partir dela, a próxima adição estende o intervalo para i + 1. A ordem das P comparações é a mesma. Há n comparações na diagonal e Q = P − n = n(n − 1)/2 dentro do laço. D conta os recordes na diagonal.

**Antes · v2**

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

**Depois · v3**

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

#### Contagem da v3

| ID | Primitivas na ordem do código | Frequência de cada uma |
| --- | --- | --- |
| c1–c2 | acesso v[0], atribuição a melhor | 1 |
| c3 | i = 0 | 1 |
| c4 | i < n | n + 1 |
| c5 | i++ | n |
| c6–c7 | acesso v[i], atribuição a soma | n |
| c8 | soma > melhor na diagonal | n |
| c9 | melhor = soma na diagonal | D |
| c10–c11 | i + 1, atribuição a j | n |
| c12 | j < n | Q + n |
| c13 | j++ | Q |
| c14–c16 | acesso v[j], adição, atribuição a soma | Q |
| c17 | soma > melhor dentro do laço | Q |
| c18 | melhor = soma dentro do laço | R − D |
| c19 | retorno | 1 |

A soma dá **F3(v) = 5 + 8n + 6Q + R**. Com R limitado por P = Q + n, **f3(n) = 7Q + 9n + 5 = (7n² + 11n + 10)/2**. A diferença para a v2 é 3n. O coeficiente quadrático continua 7/2.

Com g = n², α = 7/2, β = 9/2 e n₀ = 7, o piso vem do termo (7/2)n². O teto equivale a n(2n − 11) ≥ 10. Para todo n ≥ 7, o lado esquerdo vale pelo menos 21. Logo f3 ∈ Θ(n²).

Em n = 1.000, f3 = 3.505.505. A redução em relação à v2 é de **3.000 primitivas** no limite.

### v4 — Escolher o início pelo menor prefixo

Se U[t] é a soma dos t primeiros elementos, com U[0] = 0, então soma(i, j) = U[j + 1] − U[i]. Fixado j, o melhor intervalo que termina ali usa o menor dos prefixos U[0], …, U[j]. A v4 guarda esse mínimo. Testa o candidato antes de incluir U[j + 1] no mínimo, garantindo um intervalo não vazio. O primeiro elemento resolve j = 0. Assim um percurso substitui a enumeração de todos os inícios.

**Antes · v3**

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

**Depois · v4**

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

#### Contagem da v4

| ID | Primitivas na ordem do código | Frequência de cada uma |
| --- | --- | --- |
| c1–c2 | acesso v[0], atribuição a melhor | 1 |
| c3–c4 | acesso v[0], atribuição a prefixo | 1 |
| c5 | menor = 0 | 1 |
| c6 | prefixo < menor inicial | 1 |
| c7 | menor = prefixo inicial | A₀ |
| c8 | j = 1 | 1 |
| c9 | j < n | n |
| c10 | j++ | n − 1 |
| c11–c13 | acesso v[j], adição, atribuição a prefixo | n − 1 |
| c14–c15 | prefixo − menor, comparação com melhor | n − 1 |
| c16–c17 | prefixo − menor, atribuição a melhor | B |
| c18 | prefixo < menor no laço | n − 1 |
| c19 | menor = prefixo no laço | A − A₀ |
| c20 | retorno | 1 |

A é o número de atribuições condicionais a menor, incluindo a inicial (A₀ vale 0 ou 1). B conta as atualizações de melhor. A segunda subtração em uma atualização também custa 1. A soma dá **F4(v) = 8n + 1 + A + 2B**. Usando A ≤ n e B ≤ n − 1, **f4(n) = 11n − 1**.

Com g = n, α = 10, β = 11 e n₀ = 1, temos 10n ≤ 11n − 1 ≤ 11n, pois n − 1 ≥ 0. Logo f4 ∈ Θ(n).

Em n = 1.000, f4 = 10.999. A redução em relação à v3 é de **3.494.506 primitivas** no limite.

### v5 — Kadane com corte em zero

Seja E[j] a maior soma de um intervalo não vazio que termina em j. E[0] = v[0] e E[j] = v[j] + max(0, E[j − 1]). Logo após somar v[j], atual vale E[j], a mesma diferença entre prefixos usada em v4. Nesse momento melhor pode receber uma soma negativa. **Depois** do teste de corte, atual vale max(0, E[j]), a contribuição que pode ser levada ao próximo elemento. A inicialização aplica a mesma regra a j = 0.

**Antes · v4**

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

**Depois · v5**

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

#### Contagem da v5

| ID | Primitivas na ordem do código | Frequência de cada uma |
| --- | --- | --- |
| c1–c2 | acesso v[0], atribuição a melhor | 1 |
| c3–c4 | acesso v[0], atribuição a atual | 1 |
| c5 | atual < 0 inicial | 1 |
| c6 | atual = 0 inicial | A₀ |
| c7 | i = 1 | 1 |
| c8 | i < n | n |
| c9 | i++ | n − 1 |
| c10–c12 | acesso v[i], adição, atribuição a atual | n − 1 |
| c13 | atual > melhor | n − 1 |
| c14 | melhor = atual | B |
| c15 | atual < 0 no laço | n − 1 |
| c16 | atual = 0 no laço | A − A₀ |
| c17 | retorno | 1 |

A conta os cortes em zero, incluindo o inicial A₀. B conta os recordes que atualizam melhor. A soma dá **F5(v) = 7n + 1 + A + B**. Usando A ≤ n e B ≤ n − 1, **f5(n) = 9n**.

Com g = n, α = 9, β = 10 e n₀ = 1, vale 9n ≤ f5 = 9n ≤ 10n. Logo f5 ∈ Θ(n).

Em n = 1.000, f5 = 9.000. A redução em relação à v4 é de **1.999 primitivas** no limite.

### v6 — Kadane com decisão antes da soma

A v6 mantém E[j − 1] com seu sinal até decidir como calcular E[j]. Se é positivo, estender o intervalo melhora o candidato. Se é zero ou negativo, recomeçar em v[j] produz o mesmo candidato da recorrência de Kadane. A comparação com melhor recebe o mesmo E[j] da v5, inclusive quando todos os elementos são negativos.

**Antes · v5**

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

**Depois · v6**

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

#### Contagem da v6

| ID | Primitivas na ordem do código | Frequência de cada uma |
| --- | --- | --- |
| c1–c2 | acesso v[0], atribuição a melhor | 1 |
| c3–c4 | acesso v[0], atribuição a atual | 1 |
| c5 | i = 1 | 1 |
| c6 | i < n | n |
| c7 | i++ | n − 1 |
| c8 | atual > 0 | n − 1 |
| c9–c11 | acesso v[i], adição, atribuição a atual no ramo positivo | C |
| c12–c13 | acesso v[i], atribuição a atual no outro ramo | n − 1 − C |
| c14 | atual > melhor | n − 1 |
| c15 | melhor = atual | B |
| c16 | retorno | 1 |

C conta as vezes em que E[j − 1] > 0. Em cada iteração há um acesso e uma atribuição ao calcular atual. O ramo positivo acrescenta uma adição. A soma dá **F6(v) = 6n + 1 + C + B**. Como C e B valem no máximo n − 1, **f6(n) = 8n − 1**.

Com g = n, α = 7, β = 8 e n₀ = 1, vale 7n ≤ 8n − 1 ≤ 8n para n ≥ 1. Logo f6 ∈ Θ(n).

Em n = 1.000, f6 = 7.999. A redução em relação à v5 é de **1.001 primitivas** no limite.

### Quando o teto é atingido

Na v0 até a v3, R(v) conta recordes estritos na mesma sequência de intervalos [i, j], ordenados primeiro por i e depois por j. O primeiro intervalo empata com melhor. Em todas as entradas válidas, R ≤ P − 1. O mínimo R = 0 é atingido por um vetor de zeros. Para n = 1, mínimo e máximo reais coincidem, com 21, 20, 16 e 13 primitivas. Para n geral, mantemos a expressão exata em função de R, sem atribuir um máximo global a R.

Para v4 e v5, use [−n, …, −2, −1]. Cada novo prefixo é estritamente menor que o anterior. A maior soma terminada na posição j é v[j], pois adicionar qualquer predecessor diminui a soma. Os valores v[j] crescem estritamente. Assim, A = n e B = n − 1 nas duas versões. Temos **F4 = f4 e F5 = f5** onde essa testemunha cabe no domínio (em particular, n ≤ 65.535 satisfaz a restrição de somas em int). Na v6, basta um vetor de uns. E[j] = j + 1, cada contribuição anterior é positiva e cada soma supera melhor para j ≥ 1. Logo **C = B = n − 1 e F6 = f6**. As partes fixas das sete contagens exatas já têm a mesma ordem de crescimento dos tetos.

### Evolução dos limites

| Versão | Limite f(n) | Classe | f(1.000) | Redução |
| --- | --- | --- | --- | --- |
| v0 | (5n³ + 48n² + 49n + 30)/6 | Θ(n³) | 841.341.505 | — |
| v1 | (5n³ + 36n² + 55n + 30)/6 | Θ(n³) | 839.342.505 | 1.999.000 |
| v2 | (7n² + 17n + 10)/2 | Θ(n²) | 3.508.505 | 835.834.000 |
| v3 | (7n² + 11n + 10)/2 | Θ(n²) | 3.505.505 | 3.000 |
| v4 | 11n − 1 | Θ(n) | 10.999 | 3.494.506 |
| v5 | 9n | Θ(n) | 9.000 | 1.999 |
| v6 | 8n − 1 | Θ(n) | 7.999 | 1.001 |

As diferenças algébricas demonstram redução estrita em **todo n inteiro ≥ 1**.

| Transição | Limite anterior menos o seguinte | Por que é positivo |
| --- | --- | --- |
| v0 → v1 | 3n² − 2P = n(2n − 1) | n ≥ 1 e 2n − 1 ≥ 1 |
| v1 → v2 | 5S − n | S ≥ n, logo 5S − n ≥ 4n |
| v2 → v3 | 3n | n ≥ 1 |
| v3 → v4 | (7n² − 11n + 12)/2 | [7(n − 1)² + 3(n − 1) + 8]/2 ≥ 4 |
| v4 → v5 | 2n − 1 | pelo menos 1 |
| v5 → v6 | n + 1 | pelo menos 2 |

A tabela numérica ilustra as constantes da prova em dois tamanhos. A validade para todos os tamanhos posteriores decorre das desigualdades acima.

| Versão | n₀ | αg(n₀) | f(n₀) | βg(n₀) | αg(10) | f(10) | βg(10) |
| --- | --- | --- | --- | --- | --- | --- | --- |
| v1 | 7 | 171,5 | 649 | 686 | 500 | 1.530 | 2.000 |
| v2 | 10 | 350 | 440 | 450 | 350 | 440 | 450 |
| v3 | 7 | 171,5 | 215 | 220,5 | 350 | 410 | 450 |
| v4 | 1 | 10 | 10 | 11 | 100 | 109 | 110 |
| v5 | 1 | 9 | 9 | 10 | 90 | 90 | 100 |
| v6 | 1 | 7 | 7 | 8 | 70 | 79 | 80 |

## Etapa 3 — Equivalência e validação do contador

### Domínio

O vetor deve ser não nulo e não vazio. O algoritmo considera os primeiros n elementos, com 1 ≤ n ≤ v.length. A análise de equivalência pressupõe que somas de intervalos, prefixos e diferenças intermediárias caibam em `int`. No experimento aleatório, |v[i]| ≤ 100 e n ≤ 16.000. Logo o valor absoluto de qualquer soma de intervalo é no máximo 1.600.000. Os contadores e limites usam `long`. O experimento é sequencial.

### Testes de equivalência

A v0 foi a referência para v1 a v6. A semente 2026 reproduz os 1.000 vetores com comprimentos de 1 a 60 e elementos uniformes entre −100 e 100. Os 14 casos de borda originais foram mantidos. Eles cobrem os três sinais em vetores unitários, valores iguais positivos ou negativos, zeros, ordem crescente e inversa, negativos crescentes e decrescentes, o exemplo clássico misto, um negativo entre positivos, um positivo cercado e um vetor de dois elementos.

Os seis casos dirigidos adicionais cobrem máximo repetido, máximo no início, no meio ou no fim, alternância de sinais e um vetor aleatório reproduzível de comprimento 320. Para comprimentos 1 a 5, a enumeração exaustiva usou o alfabeto {−2, −1, 0, 1, 2}.

| Grupo | Entradas efetivamente executadas |
| --- | --- |
| Dirigidos (14 originais + 6 adicionais) | 20 |
| Aleatórios com semente fixa | 1.000 |
| Exaustivos (5 + 25 + 125 + 625 + 3.125) | 3.905 |
| Total | 4.925 |

As seis comparações por entrada produziram **29.550 comparações de saída sem divergência**. Durante a revisão, o arquivo avulso `MaxSub.java` (não incluído na cópia final de entrega) também compilou e executou seu teste próprio de 13 casos de borda e 1.000 aleatórios. Essa segunda execução tem cobertura sobreposta e fica fora do total acima. [Saída de TesteEquivalencia](resultados/teste_equivalencia.txt)

### Referência independente do contador

Para cada vetor pequeno, o oráculo constrói a tabela U de prefixos em long e calcula cada intervalo por U[fim + 1] − U[início]. Na ordem (início, fim), conta os recordes estritos R. Também reúne E[j], a maior soma entre todos os intervalos que terminam em j. Disso obtém os três eventos das versões lineares.

- **A** conta os índices com E[j] < 0. De fato, E[j] = U[j + 1] − min(U[0], …, U[j]). E[j] < 0 significa um novo mínimo de prefixo na v4 e um corte em zero na v5.
- **B** conta os novos recordes estritos de E[j] após a posição zero.
- **C** conta os j de 1 a n − 1 com E[j − 1] > 0.

O oráculo usa esses eventos nas expressões F0 a F6. Ele trabalha a partir do vetor e não consulta o contador instrumentado. A cada comparação, o teste verificou a saída contra a v0 e o par sem instrumentação, a igualdade com F e o limite f. Além disso, fixou no teste os seguintes totais obtidos por traçado manual.

| Entrada | v0 | v1 | v2 | v3 | v4 | v5 | v6 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [1] e [0] | 21 | 20 | 16 | 13 | 9 | 8 | 7 |
| [−1] | 21 | 20 | 16 | 13 | 10 | 9 | 7 |
| [1, 2] | 58 | 52 | 34 | 28 | 19 | 16 | 15 |
| [−2, −1] | 58 | 52 | 34 | 28 | 21 | 18 | 14 |

Por exemplo, em [1] a v0 executa 2 primitivas na inicialização de melhor, 4 no controle de i e 4 no de j. A guarda custa 1, a inicialização de soma custa 1 e o controle de k custa 4. A soma de v[k] custa 3, a comparação com melhor custa 1 e o retorno custa 1. Total = 21. A v1 remove a guarda. A v2 substitui o controle de k e a soma recalculada pela atualização direta. Na v3 a soma inicial lê v[i] e o laço j termina já no primeiro teste.

Foram **639 casos × 7 versões = 4.473 comparações**. Há cinco traçados em vetores distintos, oito outros dirigidos, um prefixo de tamanho 2 com sentinela 100 fora do intervalo e todos os 625 vetores de comprimento 4 no alfabeto escolhido. O teste verificou ainda os sete valores de f(1.000), o melhor caso da v0, um valor acima da capacidade de int, seis reduções em n = 1 a 1.000 e 15 igualdades com os limites de v4 a v6 nas testemunhas da etapa 2. [Saída de TesteContador](resultados/teste_contador.txt)

### Diagnóstico de overflow

Em [Integer.MIN_VALUE, −1], a soma matemática dos dois elementos é −2.147.483.649. A execução Java da força bruta produziu 2.147.483.647 por overflow. V4, v5 e v6 retornaram −1. Esse diagnóstico foi executado e registrado separadamente dos 4.925 casos do domínio válido. A v0 conserva a aritmética do algoritmo original.

## Etapa 4 — Contador e tempo de execução

### Ambiente e protocolo

A execução ocorreu em 2 de dezembro de 2026, em Windows 11 amd64, num Acer Nitro ANV15-52 com Intel Core i5-13420H. Foram identificados 8 núcleos físicos e 12 processadores lógicos disponíveis à JVM. O sistema informou 16.869.351.424 bytes (15,71 GiB) de RAM física visível. O modelo veio do registro do Windows, os núcleos físicos de psutil e a RAM do sistema via MXBean. O Java foi Eclipse Adoptium 25.0.5+8-LTS, com OpenJDK 64-Bit Server VM e sem opções explícitas de JVM. O ambiente de execução tinha permissões restritas. A detecção de hipervisor e o isolamento de outros processos não foram aferidos. [Registro da execução](resultados/maquina.txt)

- **Entrada.** Um vetor aleatório por n, com `java.util.Random(2026L + n)` e valores em [−100, 100]. Todas as versões recebem o mesmo objeto. Em tamanhos comuns ao contador e ao cronômetro, o vetor aleatório também é compartilhado entre as etapas.
- **Aquecimento.** Em n = 128, cada versão cúbica executou 100 chamadas, cada quadrática 1.200 e cada linear 16.000. Houve ainda três lotes fora da medição para cada par (versão, tamanho).
- **Medição.** `System.nanoTime()` envolve a execução de um lote com o código de Versoes.java. Geração, instrumentação, impressão e gravação ficam fora do intervalo. Uma leitura volátil fornece a entrada de cada chamada. O laço do lote e a soma local das respostas fazem parte da duração medida. A soma de controle é consumida depois do cronômetro.
- **Repetições.** Foram 15 rodadas por tamanho. A primeira versão muda ciclicamente a cada rodada. Nas cúbicas e quadráticas, cada lote tem uma chamada. Nas lineares, são max(16, ⌊262144/n⌋) chamadas. Dividimos a duração inteira do lote pelo número de chamadas antes de calcular a mediana, o 8º valor ordenado. Em n = 2.000 há 131 chamadas por lote linear.
- **Cobertura.** As sete versões completaram os oito tamanhos comuns até 2.000. As cinco não cúbicas completaram também 4.000, 8.000 e 16.000. Foram 71 pares (versão, n) e 1.065 medições de lote. [Medições individuais](resultados/medicoes.csv)

### Contagem sobre entradas compartilhadas

Para n = 1, 2, 10, 100 e 300, foram executados três perfis por versão. O aleatório usa a mesma faixa do experimento de tempo. Os diagnósticos [1, …, n] e [−n, …, −1] permitem verificar as testemunhas. Em n = 300 eles incluem valores fora de [−100, 100]. Os tempos apresentados abaixo usam exclusivamente o perfil aleatório.

| Versão em n = 100 | Aleatório | Positivo | Negativo crescente | Limite |
| --- | --- | --- | --- | --- |
| v0 | 909.119 | 909.204 | 909.204 | 914.155 |
| v1 | 889.219 | 889.304 | 889.304 | 894.255 |
| v2 | 30.819 | 30.904 | 30.904 | 35.855 |
| v3 | 30.519 | 30.604 | 30.604 | 35.555 |
| v4 | 844 | 999 | 1.099 | 1.099 |
| v5 | 733 | 800 | 900 | 900 |
| v6 | 689 | 799 | 700 | 799 |

Nas **105 contagens** houve igualdade com a referência exata e respeito ao limite. Em **17** houve também igualdade com o limite. A coluna de igualdade com o limite registra uma propriedade da entrada. Por exemplo, na v4 com n = 100 o aleatório executou 844 primitivas, enquanto a testemunha negativa executou 1.099. O número de operações atribuídas à execução é sempre o valor observado pela instrumentação. [Contagens, referências e limites](resultados/contador.csv)

### Medianas por chamada

Para facilitar a leitura, as colunas de v0 a v3 estão em **milissegundos** e as de v4 a v6 em **microssegundos**. O CSV conserva a precisão do quociente em nanossegundos por chamada. O traço indica um tamanho fora do protocolo daquela versão.

| n | v0 ms | v1 ms | v2 ms | v3 ms | v4 µs | v5 µs | v6 µs |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 100 | 0,0277 | 0,0253 | 0,0013 | 0,0014 | 0,053 | 0,060 | 0,050 |
| 200 | 0,2000 | 0,1924 | 0,0045 | 0,0049 | 0,108 | 0,125 | 0,069 |
| 400 | 1,8042 | 1,7888 | 0,0207 | 0,0195 | 0,224 | 0,260 | 0,139 |
| 600 | 6,6303 | 6,5934 | 0,0441 | 0,0433 | 0,325 | 0,394 | 0,200 |
| 800 | 17,2429 | 16,8126 | 0,0777 | 0,0765 | 0,449 | 0,533 | 0,241 |
| 1.000 | 33,7321 | 33,5845 | 0,1207 | 0,1232 | 0,557 | 0,664 | 0,321 |
| 1.500 | 172,4949 | 172,5844 | 0,3921 | 0,4111 | 1,676 | 1,836 | 0,802 |
| 2.000 | 409,8926 | 409,6742 | 0,6889 | 0,7233 | 2,215 | 2,444 | 1,065 |
| 4.000 | — | — | 2,7431 | 2,8513 | 4,472 | 4,925 | 2,157 |
| 8.000 | — | — | 10,8703 | 11,3017 | 8,953 | 9,775 | 4,184 |
| 16.000 | — | — | 43,5444 | 45,1524 | 17,919 | 19,638 | 8,606 |

![Gráfico de tempo de execução](resultados/tempo_x_n.png)

<!-- Para inserir o gráfico, remova este comentário e substitua o marcador por: ![Medianas por chamada das sete versões, nos tamanhos efetivamente medidos.](resultados/tempo_x_n.png) -->

A escala logarítmica permite mostrar no mesmo plano chamadas de dezenas de nanossegundos e de centenas de milissegundos. Para a mesma entrada de n = 2.000, as 15 medições de v0 variaram de 392,61 a 412,50 ms. Na v6, as médias por chamada dos lotes variaram de 1,060 a 1,072 µs. [Medianas e razões](resultados/tempos.csv)

![Gráfico de tempo dividido por f(n)](resultados/razao_x_n.png)

<!-- Para inserir o gráfico, remova este comentário e substitua o marcador por: ![Tempo mediano em nanossegundos dividido pelo limite didático de primitivas de cada versão.](resultados/razao_x_n.png) -->

Cada ponto da segunda figura é mediana_ns / f(n), onde o denominador é o limite didático daquela versão. A unidade é ns por unidade do limite. Uma linha aproximadamente horizontal em parte do intervalo indica que tempo e f(n) cresceram em proporção parecida naquela faixa. A razão varia entre versões e tamanhos. Ela não mede a duração de uma instrução da CPU.

### Ganho total

O maior tamanho comum identificado nas medianas da v0 e da v6 foi **n = 2.000**. A divisão usa os dados anteriores ao arredondamento de exibição.

- **Ganho de tempo observado.** 409.892.600 ns / 1.064,885496 ns ≈ **384.917,07×**.
- **Razão entre limites.** 6.698.683.005 / 15.999 ≈ **418.693,86×**.

O verificador releu os CSVs, recalculou os limites pelos polinômios expandidos e reconstruiu tempos por chamada, medianas e razões a partir das durações de lote. Também conferiu a ordem das versões, o número de repetições, a cobertura e os campos booleanos do contador. [Ganho calculado](resultados/ganho.csv) · [Saída da validação](resultados/validacao.txt)

## Etapa 5 — Conclusão

**A v2 trouxe o maior ganho entre refatorações consecutivas no maior tamanho comum.** Em n = 2.000, a mediana passou de 409,6742 ms na v1 para 0,6889 ms na v2, um fator de 594,7×. Em n = 1.000, essa transição também teve a maior redução absoluta do limite, de 839.342.505 para 3.508.505 primitivas. A razão matemática é que uma adição estende o intervalo anterior, eliminando a releitura dos mesmos elementos em k.

A outra mudança de classe ocorreu na **v4**. Escolher o início de cada intervalo pelo menor prefixo reduziu Θ(n²) a Θ(n). Em n = 2.000 a mediana passou de 0,7233 ms para 2,215 µs, uma redução de 326,6×. De 8.000 para 16.000 elementos, o tempo da v3 cresceu 4,00× e o da v4 cresceu 2,00×. Essa observação é compatível com as provas das duas classes.

**V1 e v3** reduziram termos inferiores. A v1 eliminou 2n² − n operações no limite, mas manteve todas as S iterações do laço mais interno. Em n = 2.000, as medianas de v0 e v1 foram 409,8926 e 409,6742 ms. Em n = 1.500, v1 ficou ligeiramente mais lenta. Na v3 o ganho teórico é 3n, com o mesmo coeficiente quadrático da v2. Em n = 1.000 a mediana de v3 foi maior que a de v2.

**V5 e v6** reduziram o coeficiente linear, de 11 para 9 e depois para 8. Em n = 16.000, v4, v5 e v6 levaram 17,919, 19,638 e 8,606 µs. A v5 levou mais tempo que a v4 em todos os tamanhos desta execução, apesar de seu limite menor. A v6 apresentou a menor mediana das três em todos os tamanhos medidos. Os dados permitem afirmar essa ordenação para esta execução.

O modelo dá peso 1 a operações Java diferentes, incluindo testes, atribuições e acessos ao vetor. A entrada determina quais ramos executam. Na máquina, custos de acesso à memória, código gerado pelo JIT e predição de desvios podem afetar cada versão de maneiras diferentes. A mudança de patamar das razões de tempo perto de n = 1.500 também pode refletir frequência do processador ou atividade concorrente. Não medimos essa frequência, contadores de hardware nem o código de máquina, e as amostras vieram de uma única JVM, com um vetor por tamanho. Por isso os dados não permitem isolar nenhuma dessas causas.

O ganho medido de **384.917,07×** e a razão de limites de **418.693,86×** respondem a perguntas distintas. As provas estabelecem o crescimento com n. Os traçados e o oráculo verificam quantas primitivas ocorreram nas entradas testadas. As medianas quantificam quanto tempo as implementações levaram neste ambiente.
