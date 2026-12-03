"""Junta a capa e as cinco etapas de relatorio/ (nesta ordem) e gera o PDF do relatório.

Saída: relatorio/relatorio-tema-6-subarray-de-soma-maxima.pdf
Requer o pacote markdown (python -m pip install markdown) e o Microsoft Edge ou o Google Chrome,
usados em modo headless para imprimir o HTML em PDF.
"""
import os
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

import markdown

PASTA = Path(__file__).resolve().parent.parent / "relatorio"
PDF = PASTA / "relatorio-tema-6-subarray-de-soma-maxima.pdf"
# Mesma ordem pedida na seção 6 do enunciado.
PARTES = ["capa.md", "etapa-1-analisar-a-versao-0.md", "etapa-2-refatorar.md",
          "etapa-3-provar-que-continua-certo.md", "etapa-4-medir-de-verdade.md", "etapa-5-concluir.md"]
NAVEGADORES = [
    r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
    r"C:\Program Files\Microsoft\Edge\Application\msedge.exe",
    r"C:\Program Files\Google\Chrome\Application\chrome.exe",
    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
    "microsoft-edge", "google-chrome", "chromium", "chromium-browser",
]

CSS = """
@page { size: A4; margin: 17mm 15mm 18mm 15mm;
  @bottom-right { content: counter(page) " / " counter(pages); font: 8.5pt 'Segoe UI', Arial, sans-serif; color: #666; }
  @bottom-left { content: "maxSub · Complexidade de Algoritmos · Tema 6"; font: 8.5pt 'Segoe UI', Arial, sans-serif; color: #666; } }
body { font-family: 'Segoe UI', Arial, sans-serif; font-size: 10.3pt; line-height: 1.42; color: #1b1b1b; }
h1 { font-size: 18pt; margin: 0 0 .5em; padding-bottom: .2em; border-bottom: 2px solid #2b2b5e; color: #2b2b5e;
     break-before: page; }
h1.capa { break-before: avoid; font-size: 22pt; margin-top: 30mm; }
h2 { font-size: 13pt; color: #2b2b5e; margin: 1.3em 0 .4em; break-after: avoid; }
h3 { font-size: 11pt; margin: 1em 0 .3em; break-after: avoid; }
p { margin: .45em 0; }
table { border-collapse: collapse; width: 100%; font-size: 8.8pt; margin: .55em 0 .8em; }
tr, img, pre, figure { break-inside: avoid; }
th, td { border: 1px solid #b9b9c9; padding: 2.5px 5px; vertical-align: top; text-align: left; }
th { background: #ebebf4; }
pre { background: #f5f6f9; border: 1px solid #d9dbe3; border-radius: 3px; padding: 6px 9px; font-size: 8.4pt;
      line-height: 1.32; white-space: pre-wrap; margin: .5em 0; }
code { font-family: Consolas, 'Courier New', monospace; font-size: .93em; }
figure { margin: .7em 0; text-align: center; }
figure img { max-width: 100%; max-height: 105mm; }
figcaption { font-size: 8.8pt; color: #444; margin-top: .25em; }
ul { margin: .3em 0 .5em; padding-left: 1.4em; }
li { margin: .15em 0; }
"""


def montar_markdown():
    blocos = [(PASTA / nome).read_text(encoding="utf-8").strip() for nome in PARTES]
    return "\n\n".join(blocos) + "\n"


def para_html(texto):
    corpo = markdown.markdown(texto, extensions=["tables", "fenced_code", "sane_lists"])
    corpo = corpo.replace("<h1>", '<h1 class="capa">', 1)
    corpo = re.sub(r'<p><img alt="([^"]*)" src="([^"]+)" /></p>',
                   r'<figure><img alt="\1" src="\2" /><figcaption>\1</figcaption></figure>', corpo)
    # No PDF, um link para arquivo local viraria um caminho absoluto desta máquina.
    # Troca por texto com o caminho relativo à raiz do repositório.
    corpo = re.sub(r'<a href="(?!https?:)(?:\.\./)*([^"]+)">([^<]+)</a>', r'\2 (<code>\1</code>)', corpo)
    return ('<!DOCTYPE html><html lang="pt-BR"><head><meta charset="utf-8">'
            f"<title>maxSub — relatório</title><style>{CSS}</style></head><body>{corpo}</body></html>")


def navegador():
    for caminho in NAVEGADORES:
        if os.path.isabs(caminho) and Path(caminho).exists():
            return caminho
        achado = shutil.which(caminho)
        if achado:
            return achado
    sys.exit("Edge ou Chrome não encontrado: instale um deles para gerar o PDF.")


def imprimir(html, destino):
    # O HTML fica em relatorio/ para que os caminhos ../resultados/*.png continuem valendo.
    temporario = PASTA / "_relatorio.html"
    temporario.write_text(html, encoding="utf-8")
    try:
        with tempfile.TemporaryDirectory() as perfil:
            subprocess.run([navegador(), "--headless=new", "--disable-gpu", "--no-first-run",
                            f"--user-data-dir={perfil}", "--no-pdf-header-footer",
                            f"--print-to-pdf={destino}", temporario.as_uri()],
                           check=True, capture_output=True, timeout=180)
    finally:
        temporario.unlink(missing_ok=True)
    if not destino.exists() or destino.stat().st_size == 0:
        sys.exit("O navegador não gerou o PDF.")


if __name__ == "__main__":
    imprimir(para_html(montar_markdown()), PDF)
    print("gerado:", PDF)
