# -*- coding: utf-8 -*-
"""Diagrama de casos de uso do sistema (Figura 7 da monografia).

Representa todas as funcionalidades oferecidas a cada ator. A pessoa idosa e
o familiar autorizado compartilham os casos de uso de cadastro, consulta,
edição e exclusão das informações de saúde; o familiar os executa sobre os
dados da pessoa idosa com quem mantém vínculo ativo. Os casos de uso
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

# casos de uso dos dois atores (coluna central)
XC = 5.5
conta = caso(XC, 9.05, 'Cadastrar conta', w=2.6)
uc01  = caso(XC, 8.2, 'UC01 – Autenticar', w=2.6)
uc02  = caso(XC, 7.3, 'UC02 – Cadastrar medicamento', w=3.0)
ax.add_patch(FancyBboxPatch((3.9, 4.1), 3.2, 2.75, boxstyle='round,pad=0.02,rounding_size=0.15',
                            fill=False, ec='#8FAADC', lw=1.1, ls='--'))
ax.text(XC, 4.33, 'análogos ao UC02, sem descrição textual própria',
        ha='center', va='center', fontsize=7.6, style='italic', color=CINZA)
analogos = [caso(XC, y, r, w=2.75, h=0.52, fs=8.8) for r, y in [
    ('Cadastrar alergia', 6.5), ('Cadastrar contato médico', 5.93),
    ('Registrar consulta', 5.36), ('Registrar observação pessoal', 4.79)]]
manter = caso(XC, 3.5, 'UC06 – Consultar, editar\ne excluir registros', w=3.0, h=0.8, fs=9.0)
compartilhados = [conta, uc01, uc02, *analogos, manter]

# casos de uso exclusivos de cada ator (parte inferior)
uc03 = caso(4.0, 2.3, 'UC03 – Convidar familiar', w=2.9)
uc05 = caso(4.0, 1.35, 'UC05 – Revogar vínculo', w=2.9)
uc04 = caso(7.05, 1.85, 'UC04 – Aceitar vínculo', w=2.6)

# atores
def ator(x, y, nome):
    ax.add_patch(Circle((x, y + 0.52), 0.21, fill=False, ec='#111111', lw=1.5))
    ax.plot([x, x], [y + 0.31, y - 0.28], color='#111111', lw=1.5)
    ax.plot([x - 0.38, x + 0.38], [y + 0.12, y + 0.12], color='#111111', lw=1.5)
    ax.plot([x, x - 0.30], [y - 0.28, y - 0.85], color='#111111', lw=1.5)
    ax.plot([x, x + 0.30], [y - 0.28, y - 0.85], color='#111111', lw=1.5)
    ax.text(x, y - 1.12, nome, ha='center', va='center', fontsize=10.5, fontweight='bold')

AI = (1.0, 5.6)
AF = (10.0, 5.6)
ator(*AI, 'Pessoa idosa')
ator(*AF, 'Familiar\nautorizado')

def liga(origem, alvo, lado):
    x0, y0 = origem
    esq, dir_, y = alvo
    if lado == 'e':
        ax.plot([x0 + 0.42, esq + 0.05], [y0 + 0.10, y], color='#111111', lw=1.0)
    else:
        ax.plot([x0 - 0.42, dir_ - 0.05], [y0 + 0.10, y], color='#111111', lw=1.0)

for alvo in [*compartilhados, uc03, uc05]:
    liga(AI, alvo, 'e')
for alvo in [*compartilhados, uc04]:
    liga(AF, alvo, 'd')

ax.text(5.5, 0.35, 'Os casos de uso numerados têm descrição textual no Apêndice A.',
        ha='center', va='center', fontsize=8.6, style='italic', color=CINZA)

plt.tight_layout()
fig.savefig('diagrama-casos-de-uso.png', dpi=200, facecolor='white',
            bbox_inches='tight', pad_inches=0.18)
print('[ok] diagrama-casos-de-uso.png')
