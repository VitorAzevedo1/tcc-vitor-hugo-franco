# -*- coding: utf-8 -*-
"""Figura 3 da monografia — arquitetura de referência cliente-servidor com
camadas. Não representa a aplicação entregue: assinala em traço interrompido
o cliente que permanece fora do escopo desta entrega.

Uso:   python3 figura3-arquitetura-referencia.py
Saída: figura3-arquitetura-referencia.png
Requer: matplotlib  (pip install matplotlib)
"""

import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch, FancyArrowPatch

L, H = 1448, 596
VERDE_B, VERDE_F = '#4A9D5F', '#F2FAF3'
AMBAR_B, AMBAR_F = '#D99A2B', '#FFF8EC'
AZUL_B, AZUL_F = '#2F669F', '#EFF5FC'
CINZA_B, CINZA_T = '#9AA7B4', '#55606B'

fig, ax = plt.subplots(figsize=(L / 100, H / 100), dpi=100)
ax.set_xlim(0, L); ax.set_ylim(H, 0); ax.axis('off')
fig.subplots_adjust(left=0, right=1, top=1, bottom=0)


def caixa(x0, y0, x1, y1, fc, ec, tracejada=False, lw=1.8, r=10):
    ax.add_patch(FancyBboxPatch(
        (x0, y0), x1 - x0, y1 - y0,
        boxstyle=f'round,pad=0,rounding_size={r}',
        fc=fc, ec=ec, lw=lw,
        linestyle=(0, (5, 3)) if tracejada else 'solid'))


ax.text(724, 44, 'Arquitetura de referência: cliente-servidor com camadas',
        ha='center', va='center', fontsize=21, fontweight='bold', color='#1F2D3D')

# ── atores ──────────────────────────────────────────────────────────────────
caixa(22, 196, 196, 268, 'white', AZUL_B, lw=1.4, r=9)
ax.text(109, 222, 'Pessoa idosa', ha='center', va='center',
        fontsize=11.5, fontweight='bold', color='#1F3A52')
ax.text(109, 246, 'titular dos dados', ha='center', va='center',
        fontsize=9.5, color=CINZA_T)

caixa(22, 300, 196, 372, 'white', AZUL_B, lw=1.4, r=9)
ax.text(109, 326, 'Familiar autorizado', ha='center', va='center',
        fontsize=11.5, fontweight='bold', color='#1F3A52')
ax.text(109, 350, 'acesso com vínculo ativo', ha='center', va='center',
        fontsize=9.3, color=CINZA_T)

# ── cliente (fora do escopo) ────────────────────────────────────────────────
caixa(238, 174, 470, 394, 'white', CINZA_B, tracejada=True)
ax.text(354, 208, 'Cliente', ha='center', va='center',
        fontsize=16, fontweight='bold', color='#44515E')
ax.text(354, 234, 'React Native', ha='center', va='center',
        fontsize=11.5, style='italic', color=CINZA_T)
ax.text(354, 272, 'Interface web e móvel', ha='center', va='center',
        fontsize=11, color='#44515E')
caixa(256, 300, 452, 372, '#F4F6F8', '#D5DBE1', lw=1.0, r=7)
ax.text(354, 336, 'previsto no RNF05\nfora do escopo desta entrega',
        ha='center', va='center', fontsize=10, style='italic',
        color=CINZA_T, linespacing=1.5)

# ── servidor ────────────────────────────────────────────────────────────────
caixa(546, 142, 1098, 432, VERDE_F, VERDE_B)
ax.text(822, 176, 'Servidor — Spring Boot', ha='center', va='center',
        fontsize=16, fontweight='bold', color='#2E7D44')
ax.text(822, 203, 'expõe a API REST documentada com OpenAPI',
        ha='center', va='center', fontsize=10.5, style='italic', color='#4C6B55')

# filtro de segurança: intercepta a requisição antes dos controladores
caixa(566, 224, 1078, 256, '#F7FBF8', '#9CCBA8', lw=1.0, r=6)
ax.text(586, 240, 'Filtro JWT', ha='left', va='center', fontsize=11, fontweight='bold', color='#2E7D44')
ax.text(742, 240, 'valida o token a cada requisição',
        ha='left', va='center', fontsize=9.8, style='italic', color='#3E4A44')

CAMADAS = [
    ('Controladores', 'recebem a requisição e validam o formato', 287),
    ('Serviços', 'regras de negócio e autorização', 341),
    ('Repositórios', 'acesso aos dados via Spring Data JPA', 395),
]
for titulo, desc, yc in CAMADAS:
    caixa(566, yc - 22, 1078, yc + 22, 'white', '#9CCBA8', lw=1.2, r=7)
    ax.text(586, yc, titulo, ha='left', va='center',
            fontsize=12.5, fontweight='bold', color='#2E7D44')
    ax.text(742, yc, desc, ha='left', va='center', fontsize=10.8, color='#3E4A44')
for y0, y1 in ((256, 265), (309, 319), (363, 373)):
    ax.add_patch(FancyArrowPatch((822, y0), (822, y1), arrowstyle='-|>',
                                 mutation_scale=9, color='#6FA87C', lw=1.2))

# ── banco ───────────────────────────────────────────────────────────────────
caixa(1178, 174, 1420, 394, AMBAR_F, AMBAR_B)
ax.text(1299, 212, 'Banco de dados', ha='center', va='center',
        fontsize=15, fontweight='bold', color='#B57A14')
ax.text(1299, 238, 'MySQL 8.0', ha='center', va='center',
        fontsize=11.5, style='italic', color='#8A6418')
ax.text(1299, 299, 'Usuários, informações\nde saúde, convites\ne vínculos', ha='center',
        va='center', fontsize=10.8, color='#5E4A1E', linespacing=1.5)
ax.text(1299, 364, 'esquema gerado pelo\nmapeamento objeto-relacional',
        ha='center', va='center', fontsize=9.6, style='italic',
        color='#8A6418', linespacing=1.45)

# ── setas ───────────────────────────────────────────────────────────────────
for y in (232, 336):
    ax.add_patch(FancyArrowPatch((200, y), (232, y),
                                 arrowstyle='-|>', mutation_scale=13,
                                 color='#8E9BA8', lw=1.5, linestyle=(0, (4, 2))))
ax.add_patch(FancyArrowPatch((476, 284), (540, 284), arrowstyle='-|>',
                             mutation_scale=16, color='#4A5A66', lw=2.0))
ax.text(508, 258, 'HTTP', ha='center', va='center', fontsize=10, color=CINZA_T)
ax.add_patch(FancyArrowPatch((1104, 284), (1172, 284), arrowstyle='-|>',
                             mutation_scale=16, color='#4A5A66', lw=2.0))
ax.text(1138, 258, 'JDBC', ha='center', va='center', fontsize=10, color=CINZA_T)

# ── nota de escopo ──────────────────────────────────────────────────────────
caixa(30, 452, 1420, 538, '#F7F9FB', '#D7DEE5', lw=1.3, r=10)
ax.text(724, 480, 'A versão desenvolvida neste trabalho corresponde ao servidor e ao banco de '
                  'dados.', ha='center', va='center', fontsize=11.5,
        fontweight='bold', color='#3C4A58')
ax.text(724, 510, 'A construção do cliente permanece registrada como trabalho futuro.', ha='center', va='center',
        fontsize=10.5, color='#55606B')

fig.savefig('img/fig03_referencia.png', dpi=100, facecolor='white')
print('[ok] img/fig03_referencia.png')
