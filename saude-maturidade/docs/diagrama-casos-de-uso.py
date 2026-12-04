# -*- coding: utf-8 -*-
"""Diagrama de casos de uso do sistema (Figura 7 da monografia).

Representa todas as funcionalidades oferecidas a cada ator. Os casos de uso
numerados (UC01 a UC06) têm descrição textual no Apêndice A; os demais são
estruturalmente análogos ao UC02 ou triviais e aparecem sem número.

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
from matplotlib.patches import Ellipse, Rectangle, Circle, FancyBboxPatch

BORDA = '#2E74B5'
CINZA = '#555555'

fig, ax = plt.subplots(figsize=(9.6, 10.4))
ax.set_xlim(0, 11); ax.set_ylim(0, 11.2); ax.axis('off')

ax.text(5.5, 10.85, 'Diagrama de casos de uso do sistema',
        ha='center', va='center', fontsize=15, fontweight='bold', color='#222222')

# fronteira do sistema
ax.add_patch(Rectangle((2.2, 0.75), 6.6, 9.65, fill=False, ec='#444444', lw=1.3))
ax.text(5.5, 9.95, 'Sistema de Organização de Informações\nde Saúde Pessoal na Maturidade',
        ha='center', va='center', fontsize=10.5, fontweight='bold', color='#222222')

def caso(x, y, rotulo, w=2.9, h=0.68, fs=9.6, tracejado=False):
    ax.add_patch(Ellipse((x, y), w, h, fill=True, fc='white', ec=BORDA, lw=1.5,
                         ls='--' if tracejado else '-'))
    ax.text(x, y, rotulo, ha='center', va='center', fontsize=fs, color='#111111')
    return (x - w / 2, x + w / 2, y)

# casos compartilhados (topo, centro)
conta = caso(5.5, 9.05, 'Cadastrar conta', w=2.6)
uc01  = caso(5.5, 8.15, 'UC01 – Autenticar', w=2.6)

# coluna da pessoa idosa
XI = 4.05
uc02 = caso(XI, 6.85, 'UC02 – Cadastrar medicamento', w=3.0)
ax.add_patch(FancyBboxPatch((2.45, 3.55), 3.2, 2.75, boxstyle='round,pad=0.02,rounding_size=0.15',
                            fill=False, ec='#8FAADC', lw=1.1, ls='--'))
ax.text(XI, 3.78, 'análogos ao UC02, sem descrição textual própria',
        ha='center', va='center', fontsize=7.6, style='italic', color=CINZA)
analogos = [caso(XI, y, r, w=2.75, h=0.52, fs=8.8) for r, y in [
    ('Cadastrar alergia', 5.95), ('Cadastrar contato médico', 5.38),
    ('Registrar consulta', 4.81), ('Registrar observação pessoal', 4.24)]]
manter = caso(XI, 2.95, 'Consultar, editar e excluir\nos próprios registros', w=3.0, h=0.8, fs=9.0)
uc03 = caso(XI, 2.0, 'UC03 – Convidar familiar', w=3.0)
uc06 = caso(XI, 1.2, 'UC06 – Revogar vínculo', w=3.0)

# coluna do familiar autorizado
XF = 7.0
uc04 = caso(XF, 4.55, 'UC04 – Aceitar vínculo', w=2.9)
uc05 = caso(XF, 3.35, 'UC05 – Manter dados da\npessoa idosa vinculada', w=2.9, h=0.8)
ax.text(XF, 2.45, 'mesmas operações oferecidas à\npessoa idosa (cadastrar, consultar,\neditar e excluir), só com vínculo ativo',
        ha='center', va='center', fontsize=7.6, style='italic', color=CINZA, linespacing=1.35)

# atores
def ator(x, y, nome):
    ax.add_patch(Circle((x, y + 0.52), 0.21, fill=False, ec='#111111', lw=1.5))
    ax.plot([x, x], [y + 0.31, y - 0.28], color='#111111', lw=1.5)
    ax.plot([x - 0.38, x + 0.38], [y + 0.12, y + 0.12], color='#111111', lw=1.5)
    ax.plot([x, x - 0.30], [y - 0.28, y - 0.85], color='#111111', lw=1.5)
    ax.plot([x, x + 0.30], [y - 0.28, y - 0.85], color='#111111', lw=1.5)
    ax.text(x, y - 1.12, nome, ha='center', va='center', fontsize=10.5, fontweight='bold')

AI = (1.0, 7.25)
AF = (10.0, 4.2)
ator(*AI, 'Pessoa idosa')
ator(*AF, 'Familiar\nautorizado')

def liga(origem, alvo, lado):
    x0, y0 = origem
    esq, dir_, y = alvo
    if lado == 'e':
        ax.plot([x0 + 0.42, esq + 0.05], [y0 + 0.10, y], color='#111111', lw=1.0)
    else:
        ax.plot([x0 - 0.42, dir_ - 0.05], [y0 + 0.10, y], color='#111111', lw=1.0)

for alvo in [conta, uc01, uc02, *analogos, manter, uc03, uc06]:
    liga(AI, alvo, 'e')
for alvo in [conta, uc01, uc04, uc05]:
    liga(AF, alvo, 'd')

ax.text(5.5, 0.35, 'Os casos de uso numerados têm descrição textual no Apêndice A.',
        ha='center', va='center', fontsize=8.6, style='italic', color=CINZA)

plt.tight_layout()
fig.savefig('diagrama-casos-de-uso.png', dpi=200, facecolor='white',
            bbox_inches='tight', pad_inches=0.18)
print('[ok] diagrama-casos-de-uso.png')
