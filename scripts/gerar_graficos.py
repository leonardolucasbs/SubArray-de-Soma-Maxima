"""Desenha os gráficos do relatório.

Etapa 1: resultados/etapa-1/grafico-theta-v0.png (prova de Θ da v0, só a partir das fórmulas).
Etapa 4: resultados/etapa-4/grafico-tempo-x-n.png e grafico-tempo-por-f-x-n.png, lidos de tempos-medianas.csv.
Requer matplotlib (python -m pip install matplotlib).
"""
import csv
from collections import defaultdict
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

RESULTADOS = Path(__file__).resolve().parent.parent / "resultados"
ETAPA_1 = RESULTADOS / "etapa-1"
ETAPA_4 = RESULTADOS / "etapa-4"
CORES = {"v0": "#e34948", "v1": "#eb6834", "v2": "#eda100", "v3": "#9b7a00",
         "v4": "#2a78d6", "v5": "#7a4fd6", "v6": "#1baf7a"}


def ler_tempos():
    dados = defaultdict(lambda: {"n": [], "tempo": [], "razao": []})
    with open(ETAPA_4 / "tempos-medianas.csv", newline="", encoding="utf-8") as arquivo:
        for linha in csv.DictReader(arquivo):
            serie = dados[linha["versao"]]
            serie["n"].append(int(linha["n"]))
            serie["tempo"].append(float(linha["mediana_ns"]) / 1e6)
            serie["razao"].append(float(linha["mediana_ns"]) / int(linha["f_n"]))
    return dados


def grafico(dados, campo, titulo, rotulo_y, arquivo, log_y):
    fig, ax = plt.subplots(figsize=(8, 4.8))
    for i, (versao, serie) in enumerate(sorted(dados.items())):
        ax.plot(serie["n"], serie[campo], marker=("o", "x", "s", "+", "D", "^", "v")[i],
                linestyle=("-", "--", "-", "--", "-", "--", ":")[i], ms=5, lw=1.5,
                color=CORES.get(versao), label=versao)
    ax.set_xscale("log", base=2)
    ticks = [100, 200, 400, 800, 2000, 4000, 8000, 16000]
    ax.set_xticks(ticks, labels=[str(x) for x in ticks])
    if log_y:
        ax.set_yscale("log")
    ax.set_xlabel("n")
    ax.set_ylabel(rotulo_y)
    ax.set_title(titulo)
    ax.grid(alpha=0.25)
    ax.legend(ncol=7, fontsize=8, loc="upper center", bbox_to_anchor=(0.5, -0.15), frameon=False)
    fig.tight_layout()
    fig.savefig(ETAPA_4 / arquivo, dpi=160)
    plt.close(fig)
    print("gerado:", ETAPA_4 / arquivo)


def prova_theta():
    n = list(range(1, 17))
    fig, ax = plt.subplots(figsize=(8, 4.8))
    ax.plot(n, [x**3 / 2 for x in n], label="c₁·g(n) = n³/2", linestyle="--")
    ax.plot(n, [(5*x**3 + 48*x**2 + 49*x + 30) / 6 for x in n],
            label="f(n) = (5n³ + 48n² + 49n + 30)/6", color="#aa4330", marker="o", ms=3)
    ax.plot(n, [2*x**3 for x in n], label="c₂·g(n) = 2n³", linestyle="-.")
    ax.axvline(8, label="n₀ = 8", color="#444444", linestyle="--")
    ax.set(xlabel="Tamanho do vetor (n)", ylabel="Primitivas", title="v0: c₁·g(n) ≤ f(n) ≤ c₂·g(n) para n ≥ n₀ = 8")
    ax.set_xticks([1, 4, 8, 12, 16])
    ax.grid(alpha=0.25)
    ax.legend()
    fig.tight_layout()
    ETAPA_1.mkdir(parents=True, exist_ok=True)
    fig.savefig(ETAPA_1 / "grafico-theta-v0.png", dpi=160)
    plt.close(fig)
    print("gerado:", ETAPA_1 / "grafico-theta-v0.png")


if __name__ == "__main__":
    prova_theta()
    tempos = ler_tempos()
    grafico(tempos, "tempo", "Tempo × n (todas as versões)", "tempo (ms, escala log)",
            "grafico-tempo-x-n.png", log_y=True)
    grafico(tempos, "razao", "Tempo ÷ f(n) × n", "ns por unidade do limite didático f(n)",
            "grafico-tempo-por-f-x-n.png", log_y=True)
