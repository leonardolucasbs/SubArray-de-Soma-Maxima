"""Reconfere os CSVs do experimento com aritmética inteira e a mediana da biblioteca padrão.

Uso: python scripts/validar_resultados.py [pasta]   (padrão: resultados/etapa-4)
A pasta é relativa à raiz do repositório. O resultado também é gravado em <pasta>/validacao.txt.
Só usa a biblioteca padrão.
"""
import csv
import sys
from collections import defaultdict
from pathlib import Path
from statistics import median

RAIZ = Path(__file__).resolve().parent.parent
PASTA = RAIZ / (sys.argv[1] if len(sys.argv) > 1 else "resultados/etapa-4")
COMUNS = (100, 200, 400, 600, 800, 1000, 1500, 2000)
EXTRAS = (4000, 8000, 16000)


def ler(nome):
    with (PASTA / nome).open(encoding="utf-8", newline="") as arquivo:
        return list(csv.DictReader(arquivo))


def limites(n):
    return ((5*n**3 + 48*n**2 + 49*n + 30)//6,
            (5*n**3 + 36*n**2 + 55*n + 30)//6,
            (7*n*n + 17*n + 10)//2, (7*n*n + 11*n + 10)//2,
            11*n - 1, 9*n, 8*n - 1)


def conferir(condicao, detalhe):
    if not condicao:
        raise ValueError(f"Divergência em {detalhe}")


def validar():
    medicoes = ler("tempos-todas-medicoes.csv")
    grupos = defaultdict(dict)
    esperados = {(f"v{k}", n) for k in range(7)
                 for n in (COMUNS if k < 2 else COMUNS + EXTRAS)}
    for linha in medicoes:
        v, n = linha["versao"], int(linha["n"])
        k, r = int(v[1:]), int(linha["repeticao"])
        qtd, ns = int(linha["chamadas"]), int(linha["tempo_lote_ns"])
        conferir((v, n) in esperados and ns > 0, linha)
        conferir(qtd == (max(16, 262144//n) if k >= 4 else 1), linha)
        ordem = 1 + ((k if n in COMUNS else k-2) - (r-1)) % (7 if n in COMUNS else 5)
        conferir(int(linha["ordem"]) == ordem, linha)
        conferir(float(linha["ns_por_chamada"]) == ns/qtd, linha)
        conferir(r not in grupos[v, n], linha)
        grupos[v, n][r] = ns/qtd
    conferir(set(grupos) == esperados, "cobertura dos lotes")
    medianas = {}
    for linha in ler("tempos-medianas.csv"):
        v, n = linha["versao"], int(linha["n"])
        amostras = grupos[v, n]
        conferir(set(amostras) == set(range(1, 16)), linha)
        tempo = median(amostras.values())
        fn = limites(n)[int(v[1:])]
        conferir(float(linha["mediana_ns"]) == tempo and int(linha["f_n"]) == fn, linha)
        conferir(float(linha["ns_por_primitiva"]) == tempo/fn and (v, n) not in medianas, linha)
        medianas[v, n] = tempo
    conferir(set(medianas) == esperados, "cobertura das medianas")
    n = max(n for v, n in medianas if v == "v0" and ("v6", n) in medianas)
    ganho, = ler("ganho-total.csv")
    conferir(int(ganho["n"]) == n, ganho)
    conferir(float(ganho["ganho_real"]) == medianas["v0", n]/medianas["v6", n], ganho)
    conferir(float(ganho["razao_teorica"]) == limites(n)[0]/limites(n)[6], ganho)

    perfis = ("aleatorio", "diagnostico_positivo", "diagnostico_negativo_crescente")
    tamanhos_contador = (1, 2, 10) + COMUNS
    cobertura = {(f"v{k}", p, n) for k in range(7) for p in perfis for n in tamanhos_contador}
    linhas = ler("contador-primitivas.csv")
    for linha in linhas:
        n, v, p = int(linha["n"]), linha["versao"], linha["entrada"]
        cobertura.remove((v, p, n))
        real, folga = int(linha["executadas"]), int(linha["folga_ifs"])
        exata, teto = int(linha["contagem_exata"]), limites(n)[int(v[1:])]
        conferir(int(linha["f_n"]) == teto and folga >= 0, linha)
        conferir(int(linha["contador_pior_caso"]) == real + folga == teto, linha)
        conferir(linha["bate_com_f"] == "true" and real == exata, linha)
        conferir(linha["executadas_igual_exata"] == "true", linha)
        conferir(linha["executadas_igual_f"] == str(real == teto).lower(), linha)
    conferir(not cobertura, "cobertura dos perfis")
    return [f"OK: {len(medicoes)} lotes, {len(medianas)} medianas, {len(linhas)} contagens.",
            f"OK: executadas + folga = f(n) nas {len(linhas)} contagens.",
            "OK: cobertura, repetições, ordem, tempos por chamada, limites, razões e ganho."]


if __name__ == "__main__":
    saida = PASTA / "validacao.txt"
    saida.unlink(missing_ok=True)  # se a validação falhar, não sobra um "OK" antigo
    linhas = validar()
    texto = "\n".join(linhas) + "\n"
    saida.write_text(texto, encoding="utf-8", newline="\n")
    sys.stdout.reconfigure(encoding="utf-8")
    print(texto, end="")
    print("gravado em", saida)
