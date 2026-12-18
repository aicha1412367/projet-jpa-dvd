"""
II-4) Reverse engineering des schemas gb_client, gb_boutique, gb_stock.
Lit information_schema (via le client mysql) et produit un diagramme HTML/SVG
(une zone coloree par schema, comme le diagramme de l'enonce), ensuite exporte
en PNG et PDF avec Chrome headless.

Usage : python genere_diagramme.py <dossier_sortie>
Variable d'environnement MYSQL_PWD requise.
"""
import html
import json
import subprocess
import sys
from pathlib import Path

OUT = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()
SCHEMAS = ["gb_client", "gb_boutique", "gb_stock"]
COULEURS = {"gb_client": "#d4f5dc", "gb_boutique": "#f3d3d3", "gb_stock": "#d9d3f3"}

# position (colonne, ligne) de chaque table dans sa zone
LAYOUT = {
    "gb_client": [["pays", "ville"], ["adresse"], ["client"]],
    "gb_boutique": [["employe"], ["boutique"], ["location", "paiement"], ["vente", "ligne_vente"]],
    "gb_stock": [["langue"], ["film", "film_bonus"], ["film_categorie", "categorie"],
                 ["film_acteur", "acteur"], ["exemplaire", "tarif_film", "stock_vente"]],
}


def sql(query):
    r = subprocess.run(["mysql", "-u", "root", "-N", "-B", "-e", query],
                       capture_output=True, text=True, encoding="utf-8", check=True)
    return [line.split("\t") for line in r.stdout.splitlines() if line]


liste = ",".join(f"'{s}'" for s in SCHEMAS)
colonnes = sql(f"""SELECT table_schema, table_name, column_name, column_type, is_nullable, column_key
                   FROM information_schema.columns WHERE table_schema IN ({liste})
                   ORDER BY table_schema, table_name, ordinal_position""")
fks = sql(f"""SELECT table_schema, table_name, column_name, referenced_table_schema, referenced_table_name
              FROM information_schema.key_column_usage
              WHERE table_schema IN ({liste}) AND referenced_table_name IS NOT NULL""")

tables = {}
for sch, tab, col, typ, nul, key in colonnes:
    tables.setdefault((sch, tab), []).append((col, typ, nul, key))
fk_cols = {(s, t, c) for s, t, c, _, _ in fks}

boites = []
for sch in SCHEMAS:
    for ligne, noms in enumerate(LAYOUT[sch]):
        for col, nom in enumerate(noms):
            if (sch, nom) not in tables:
                continue
            lignes = []
            for c, typ, nul, key in tables[(sch, nom)]:
                if c in ("version", "created_at", "updated_at"):
                    continue
                icone = "🔑" if key == "PRI" else ("🔗" if (sch, nom, c) in fk_cols else ("◆" if nul == "NO" else "◇"))
                lignes.append(f'<div class="col"><span>{icone}</span>{html.escape(c)} '
                              f'<em>{html.escape(typ.upper())}</em></div>')
            lignes.append('<div class="col tech">+ version, created_at, updated_at</div>'
                          if any(c == "version" for c, *_ in tables[(sch, nom)]) else "")
            boites.append(f'<div class="table" id="{sch}.{nom}" data-zone="{sch}" data-l="{ligne}" data-c="{col}">'
                          f'<div class="titre">{nom}</div>{"".join(lignes)}</div>')

zones = "".join(f'<div class="zone" id="z-{s}" style="background:{COULEURS[s]}"><div class="nomzone">{s}</div></div>'
                for s in SCHEMAS)

page = f"""<!DOCTYPE html><html><head><meta charset="utf-8"><title>Schema GestionBoutiques</title>
<style>
 body {{ margin:0; font-family: Segoe UI, Arial, sans-serif; background:#fff; }}
 h1 {{ font-size:20px; margin:14px 20px 4px; }} p.sous {{ margin:0 20px 10px; color:#555; font-size:12px; }}
 #canvas {{ position:relative; margin:0 20px 20px; }}
 .zone {{ position:absolute; border:1px solid #bbb; border-radius:4px; }}
 .nomzone {{ background:#ddd; display:inline-block; padding:2px 30px 2px 8px; font-size:12px; border-radius:0 0 8px 0; }}
 .table {{ position:absolute; width:250px; background:#fff; border:1px solid #6b8fb3; border-radius:4px;
          box-shadow:2px 2px 4px rgba(0,0,0,.15); font-size:11px; z-index:2; }}
 .titre {{ background:#8fb4d8; font-weight:bold; padding:4px 8px; font-size:12px; }}
 .col {{ padding:1px 6px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }}
 .col span {{ display:inline-block; width:16px; font-size:9px; }}
 .col em {{ color:#666; font-style:normal; font-size:10px; }}
 .tech {{ color:#888; font-style:italic; border-top:1px dashed #ccc; }}
 svg {{ position:absolute; left:0; top:0; z-index:1; overflow:visible; }}
</style></head><body>
<h1>GestionBoutiques – schéma généré par Hibernate (reverse engineering MySQL)</h1>
<p class="sous">🔑 clé primaire · 🔗 clé étrangère · ◆ NOT NULL · ◇ NULL — les traits relient une clé étrangère à la table référencée (● côté « plusieurs »)</p>
<div id="canvas">{zones}{"".join(boites)}<svg id="liens"></svg></div>
<script>
const FKS = {json.dumps([[f"{s}.{t}", f"{rs}.{rt}"] for s, t, c, rs, rt in fks])};
const ORDRE = {json.dumps(SCHEMAS)};
const W = 250, GX = 60, GY = 30, PAD = 30;
const canvas = document.getElementById('canvas');
let y0 = 0, largeur = 0;
for (const z of ORDRE) {{
  const boxes = [...document.querySelectorAll(`.table[data-zone="${{z}}"]`)];
  const parLigne = {{}};
  boxes.forEach(b => (parLigne[b.dataset.l] ??= []).push(b));
  let y = y0 + PAD + 10, maxX = 0;
  Object.keys(parLigne).sort((a,b)=>a-b).forEach(l => {{
    let h = 0;
    parLigne[l].forEach(b => {{
      const x = PAD + b.dataset.c * (W + GX) + (l % 2 ? 140 : 0);
      b.style.left = x + 'px'; b.style.top = y + 'px';
      h = Math.max(h, b.offsetHeight); maxX = Math.max(maxX, x + W);
    }});
    y += h + GY;
  }});
  const zone = document.getElementById('z-' + z);
  zone.style.top = y0 + 'px'; zone.style.left = '0px';
  zone.dataset.h = y - y0; largeur = Math.max(largeur, maxX + PAD);
  y0 = y + 20;
}}
document.querySelectorAll('.zone').forEach(z => {{ z.style.width = largeur + 'px'; z.style.height = z.dataset.h + 'px'; }});
canvas.style.width = largeur + 'px'; canvas.style.height = y0 + 'px';
const svg = document.getElementById('liens');
svg.setAttribute('width', largeur); svg.setAttribute('height', y0);
const box = id => {{ const e = document.getElementById(id); return {{x:e.offsetLeft, y:e.offsetTop, w:e.offsetWidth, h:e.offsetHeight}}; }};
FKS.forEach(([src, dst], i) => {{
  const a = box(src), b = box(dst);
  if (src === dst) return;
  const droite = b.x + b.w/2 > a.x + a.w/2;
  const x1 = droite ? a.x + a.w : a.x, y1 = a.y + 14 + (i % 3) * 6;
  const x2 = droite ? b.x : b.x + b.w, y2 = b.y + 14;
  const dx = Math.max(60, Math.abs(x2 - x1) / 2) * (droite ? 1 : -1);
  const memeColonne = Math.abs(a.x - b.x) < 5;
  const p = document.createElementNS('http://www.w3.org/2000/svg', 'path');
  const d = memeColonne
    ? `M${{a.x+a.w}},${{y1}} C${{a.x+a.w+70}},${{y1}} ${{b.x+b.w+70}},${{y2}} ${{b.x+b.w}},${{y2}}`
    : `M${{x1}},${{y1}} C${{x1+dx}},${{y1}} ${{x2-dx}},${{y2}} ${{x2}},${{y2}}`;
  p.setAttribute('d', d); p.setAttribute('fill', 'none');
  p.setAttribute('stroke', src.split('.')[0] === dst.split('.')[0] ? '#333' : '#b03030');
  p.setAttribute('stroke-dasharray', '5,3'); p.setAttribute('stroke-width', '1.2');
  svg.appendChild(p);
  const c = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
  c.setAttribute('cx', memeColonne ? a.x + a.w : x1); c.setAttribute('cy', y1); c.setAttribute('r', 3.5);
  c.setAttribute('fill', '#333'); svg.appendChild(c);
}});
document.title = 'pret ' + largeur + 'x' + y0;
</script></body></html>"""

OUT.mkdir(parents=True, exist_ok=True)
fichier = OUT / "schema_gestion_boutiques.html"
fichier.write_text(page, encoding="utf-8")
print("HTML :", fichier)
print(len(tables), "tables,", len(fks), "cles etrangeres")
