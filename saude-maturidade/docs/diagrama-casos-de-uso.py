# -*- coding: utf-8 -*-
"""Diagrama de casos de uso do sistema (Figura 7 da monografia).

Em conformidade com o Quadro 7 e com o Apêndice A: seis casos de uso,
CU01 a CU06, com os atores corretamente associados.

Gerado em Python, e não em PlantUML como os demais diagramas, porque o
layout automático do PlantUML posiciona os dois atores do mesmo lado e
cruza as linhas de associação.

Uso:   python3 diagrama-casos-de-uso.py
Saída: diagrama-casos-de-uso.png
Requer: matplotlib  (pip install matplotlib)
"""

import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.patches import Ellipse, Rectangle, Circle

AZUL = '#1F4E79'
BORDA = '#2E74B5'

fig, ax = plt.subplots(figsize=(8.6, 9.0))
ax.set_xlim(0, 10); ax.set_ylim(0, 10); ax.axis('off')

# ── título ───────────────────────────────────────────────────────────────────
ax.text(5, 9.70, 'Diagrama de casos de uso do sistema',
        ha='center', va='center', fontsize=15, fontweight='bold', color='#222222')

# ── fronteira do sistema ─────────────────────────────────────────────────────
ax.add_patch(Rectangle((2.25, 1.45), 5.5, 7.78, fill=False, ec='#444444', lw=1.3))
ax.text(5, 8.82, 'Sistema de Organização de Informações\nde Saúde Pessoal na Maturidade',
        ha='center', va='center', fontsize=10.5, fontweight='bold', color='#222222')

# ── casos de uso ─────────────────────────────────────────────────────────────
CASOS = [
    ('CU01 – Autenticar',                    7.92, 'ambos'),
    ('CU02 – Cadastrar medicamento',         7.00, 'idosa'),
    ('CU03 – Convidar familiar',             5.95, 'idosa'),
    ('CU06 – Revogar vínculo',               4.90, 'idosa'),
    ('CU04 – Aceitar vínculo',               3.60, 'familiar'),
    ('CU05 – Consultar dados\ncomo familiar', 2.35, 'familiar'),
]
RX, RY = 2.05, 0.46          # semieixos da elipse
pontos = {}
for rotulo, y, ator in CASOS:
    ax.add_patch(Ellipse((5, y), RX * 2, RY * 2, fill=True, fc='white', ec=BORDA, lw=1.6))
    ax.text(5, y, rotulo, ha='center', va='center', fontsize=10, color='#111111')
    pontos[rotulo] = (y, ator)

# ── atores ───────────────────────────────────────────────────────────────────
def ator(x, y, nome):
    ax.add_patch(Circle((x, y + 0.52), 0.21, fill=False, ec='#111111', lw=1.5))
    ax.plot([x, x], [y + 0.31, y - 0.28], color='#111111', lw=1.5)
    ax.plot([x - 0.38, x + 0.38], [y + 0.12, y + 0.12], color='#111111', lw=1.5)
    ax.plot([x, x - 0.30], [y - 0.28, y - 0.85], color='#111111', lw=1.5)
    ax.plot([x, x + 0.30], [y - 0.28, y - 0.85], color='#111111', lw=1.5)
    ax.text(x, y - 1.12, nome, ha='center', va='center', fontsize=10.5, fontweight='bold')

X_IDOSA, Y_IDOSA = 1.05, 6.45
X_FAM,   Y_FAM   = 8.95, 4.20
ator(X_IDOSA, Y_IDOSA, 'Pessoa idosa')
ator(X_FAM,   Y_FAM,   'Familiar autorizado')

# ── associações ──────────────────────────────────────────────────────────────
for rotulo, (y, quem) in pontos.items():
    if quem in ('idosa', 'ambos'):
        ax.plot([X_IDOSA + 0.42, 5 - RX + 0.10], [Y_IDOSA + 0.10, y],
                color='#111111', lw=1.1, solid_capstyle='round')
    if quem in ('familiar', 'ambos'):
        ax.plot([X_FAM - 0.42, 5 + RX - 0.10], [Y_FAM + 0.10, y],
                color='#111111', lw=1.1, solid_capstyle='round')

# ── nota ─────────────────────────────────────────────────────────────────────
ax.text(5, 0.92,
        'Os cadastros de alergias, contatos médicos, consultas e observações pessoais são\n'
        'estruturalmente análogos ao CU02 e não foram detalhados individualmente (Seção 4.3).',
        ha='center', va='center', fontsize=8.6, style='italic', color='#555555')

plt.tight_layout()
fig.savefig('diagrama-casos-de-uso.png', dpi=200, facecolor='white',
            bbox_inches='tight', pad_inches=0.18)
print('[ok] diagrama-casos-de-uso.png')
