#!/usr/bin/env python3
"""Icône, écran de démarrage et visuels de Grand bazar, dessinés en SVG puis rendus par Chromium.

    python3 outils/icone.py     # régénère les icônes Android et iOS (déterministe)

L'icône est le visage de Babou, le caméléon chineur (mêmes couleurs que dans le jeu, voir
ui/components/Mascot.kt) : pas de texte, lisible à 48 px. La variante de saison (bonnet et guirlande
de fin d'année) est rendue dans `vitrine/`.
"""
import json
import pathlib
import subprocess
import sys
import tempfile

from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "androidApp/src/main/res"
IOS = ROOT / "iosApp/iosApp/Assets.xcassets"
VITRINE = ROOT / "vitrine"

INK = "#3A2312"
BODY = "#5DAE47"
BODY_DARK = "#517D34"
BELLY = "#A6D29A"
SPOT = "#4A7A30"
WARM = "#E8973A"
WARM_LIGHT = "#F7D58A"


def babou(saison: bool = False) -> str:
    """Le visage de Babou, le caméléon chineur, dans un repère de 100 x 100 (couleurs de Mascot.kt)."""
    casque = (
        f'<path d="M26 54L50 8L76 50Z" fill="{BODY_DARK}" stroke-linejoin="round"/>'
        f'<path d="M31 52L50 15L71 49Z" fill="{BODY}"/>'
        f'<ellipse cx="46" cy="36" rx="3.500" ry="2.500" fill="{SPOT}"/>'
        f'<ellipse cx="56" cy="30" rx="3" ry="2.200" fill="{SPOT}"/>'
        f'<ellipse cx="58" cy="42" rx="3.200" ry="2.400" fill="{SPOT}"/>'
    )
    if saison:
        casque += (
            '<path d="M33 30Q52 20 68 28L80 6Z" fill="#C8341F"/>'
            '<rect x="30" y="26" width="40" height="8" rx="4" fill="#FFF7E8" transform="rotate(-8 50 30)"/>'
            '<circle cx="80" cy="7" r="5" fill="#FFF7E8"/>'
        )
    tete = (
        f'<ellipse cx="50" cy="62" rx="42" ry="30" fill="{BODY_DARK}"/>'
        f'<ellipse cx="50" cy="61" rx="39.500" ry="27.500" fill="{BODY}"/>'
        f'<path d="M14 72Q48 94 88 70" stroke="{BELLY}" stroke-width="5" fill="none" stroke-linecap="round"/>'
        f'<ellipse cx="22" cy="58" rx="4" ry="3" fill="{SPOT}"/>'
        f'<ellipse cx="30" cy="72" rx="3.200" ry="2.400" fill="{SPOT}"/>'
    )
    oeil = (
        f'<circle cx="56" cy="54" r="19" fill="{BODY_DARK}"/>'
        f'<circle cx="56" cy="54" r="16.500" fill="{BODY}"/>'
        '<circle cx="56" cy="54" r="11" fill="#fff"/>'
        f'<circle cx="59.500" cy="54" r="6" fill="{INK}"/>'
        '<circle cx="57.500" cy="51.500" r="2.200" fill="#fff"/>'
    )
    bouche = (
        f'<path d="M70 74Q80 79 89 69" stroke="{INK}" stroke-width="3" fill="none" stroke-linecap="round"/>'
        f'<circle cx="86" cy="60" r="1.600" fill="{INK}"/>'
    )
    guirlande = ""
    if saison:
        guirlande = f'<path d="M8 90Q50 74 92 90" stroke="{INK}" stroke-width="1.200" fill="none"/>' + "".join(
            f'<circle cx="{12 + i * 11}" cy="{88 - 7 * (1 - ((i - 3.5) / 3.5) ** 2):.1f}" r="2.600" fill="{c}"/>'
            for i, c in enumerate(("#F2C230", "#C8341F", "#2F6FA8", "#F2C230", "#C8341F", "#2F6FA8", "#F2C230", "#C8341F"))
        )
    return casque + tete + oeil + bouche + guirlande


def fond(shape: str) -> str:
    """Fond d'auvent orangé en dégradé, avec un halo clair derrière Babou."""
    return (
        '<defs><radialGradient id="g" cx="50%" cy="42%" r="70%">'
        f'<stop offset="0" stop-color="{WARM_LIGHT}"/><stop offset="1" stop-color="{WARM}"/></radialGradient></defs>'
        + shape
    )


def svg(inner: str) -> str:
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">{inner}</svg>'


def pose(scale: float, saison: bool = False, dy: float = 0.0) -> str:
    """Babou centré, à l'échelle [scale] du canevas."""
    off = 50 * (1 - scale)
    return f'<g transform="translate({off} {off + dy}) scale({scale})">{babou(saison)}</g>'


def icone(saison: bool = False) -> str:
    return svg(fond('<rect width="100" height="100" rx="22" fill="url(#g)"/>') + pose(0.86, saison, 1.5))


def premier_plan() -> str:
    """Icône adaptative : Babou dans la zone sûre (66 % du canevas), fond fourni par le système."""
    return svg(pose(0.56, dy=0.8))


def arriere_plan() -> str:
    return svg(fond('<rect width="100" height="100" fill="url(#g)"/>'))


def demarrage() -> str:
    """Écran de démarrage du système : Babou seul, dans le disque central du canevas."""
    return svg(pose(0.5, dy=0.8))


def plein(inner_scale: float = 0.78) -> str:
    """Icône iOS : carré plein (le système arrondit les coins)."""
    return svg(fond('<rect width="100" height="100" fill="url(#g)"/>') + pose(inner_scale, dy=1.5))


def rendre(jobs: list[tuple[str, int, pathlib.Path]]) -> None:
    with tempfile.TemporaryDirectory() as tmp:
        plan = []
        for i, (markup, size, out) in enumerate(jobs):
            plan.append({"svg": markup, "taille": size, "sortie": f"{tmp}/{i}.png"})
        spec = pathlib.Path(tmp) / "travaux.json"
        spec.write_text(json.dumps(plan))
        subprocess.run(["node", str(ROOT / "outils/rendre.js"), str(spec)], check=True)
        for i, (_, _, out) in enumerate(jobs):
            out.parent.mkdir(parents=True, exist_ok=True)
            image = Image.open(f"{tmp}/{i}.png").convert("RGBA")
            if out.suffix == ".webp":
                image.save(out, "WEBP", quality=92, method=6)
            elif out.name.startswith("AppIcon"):
                flat = Image.new("RGB", image.size, WARM)
                flat.paste(image, mask=image.split()[3])
                flat.save(out, "PNG", optimize=True)
            else:
                image.save(out, "PNG", optimize=True)


DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}

if __name__ == "__main__":
    jobs = []
    for name, k in DENSITIES.items():
        jobs.append((premier_plan(), round(108 * k), RES / f"mipmap-{name}/ic_launcher_foreground.webp"))
        jobs.append((demarrage(), round(288 * k), RES / f"drawable-{name}/splash_icon.webp"))
    jobs.append((plein(), 1024, IOS / "AppIcon.appiconset/AppIcon-512@2x.png"))
    for i, size in enumerate((200, 400, 600), start=1):
        jobs.append((svg(pose(0.9)), size, IOS / f"Splash.imageset/splash-{i}x.png"))
    jobs.append((icone(), 512, VITRINE / "icone-512.png"))
    jobs.append((icone(), 48, VITRINE / "icone-48.png"))
    jobs.append((icone(saison=True), 512, VITRINE / "icone-saison-512.png"))
    jobs.append((icone(saison=True), 48, VITRINE / "icone-saison-48.png"))
    rendre(jobs)
    print(f"{len(jobs)} images écrites")
