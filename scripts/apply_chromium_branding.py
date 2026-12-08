#!/usr/bin/env python3
"""Apply Webview Browser product name and launcher art to a Chromium checkout."""

from __future__ import annotations

import argparse
import re
import shutil
from pathlib import Path

DENSITIES = ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")

ANDROID_BITMAP_DRAWABLE = """<?xml version="1.0" encoding="utf-8"?>
<bitmap xmlns:android="http://schemas.android.com/apk/res/android"
    android:src="@mipmap/app_icon"
    android:gravity="center" />
"""


def replace_grit_message(
    grd_file: Path, message_name: str, new_text: str, required: bool = True
) -> int:
    source = grd_file.read_text(encoding="utf-8")
    pattern = re.compile(
        rf'(<message\b(?=[^>]*\bname="{re.escape(message_name)}")[^>]*>)(.*?)(</message>)',
        re.DOTALL,
    )
    updated, count = pattern.subn(
        lambda match: match.group(1) + "\n    " + new_text + "\n    " + match.group(3),
        source,
    )
    if required and count != 1:
        raise RuntimeError(
            f"Esperava encontrar exatamente uma mensagem {message_name} em {grd_file}; "
            f"encontrei {count}."
        )
    if count:
        grd_file.write_text(updated, encoding="utf-8")
    return count


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--chromium-src", required=True, type=Path)
    parser.add_argument("--app-res", required=True, type=Path)
    args = parser.parse_args()

    src = args.chromium_src.resolve()
    app_res = args.app_res.resolve()

    if not (src / "chrome" / "android" / "BUILD.gn").is_file():
        raise SystemExit(f"Checkout Chromium inválido: {src}")
    if not app_res.is_dir():
        raise SystemExit(f"Recursos de ícone não encontrados: {app_res}")

    # The Chromium Android resource target includes app_icon.png at these
    # densities. Use the finished titled PNG from the user's official icon ZIP.
    icon_dest = src / "chrome" / "android" / "java" / "res_chromium_base"
    copied: list[Path] = []
    for density in DENSITIES:
        image = app_res / f"mipmap-{density}" / "ic_launcher.png"
        destination = icon_dest / f"mipmap-{density}" / "app_icon.png"
        if not image.is_file():
            raise RuntimeError(f"Ícone oficial ausente: {image}")
        destination.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(image, destination)
        copied.append(destination)

    # The public Chromium APK manifest references these launcher drawables.
    # Both point to the composed artwork so the app keeps the embedded title.
    base_drawables = src / "chrome" / "android" / "java" / "res_base" / "drawable"
    for filename in ("ic_launcher.xml", "ic_launcher_round.xml"):
        destination = base_drawables / filename
        if not destination.is_file():
            raise RuntimeError(f"Recurso launcher do Chromium não encontrado: {destination}")
        destination.write_text(ANDROID_BITMAP_DRAWABLE, encoding="utf-8")

    chromium_strings = src / "chrome" / "app" / "chromium_strings.grd"
    if not chromium_strings.is_file():
        raise RuntimeError(f"Arquivo de identidade Chromium ausente: {chromium_strings}")

    replace_grit_message(chromium_strings, "IDS_PRODUCT_NAME", "Webview Browser")
    replace_grit_message(chromium_strings, "IDS_SHORT_PRODUCT_NAME", "Webview Browser")
    replace_grit_message(
        chromium_strings,
        "IDS_APP_MENU_YOUR_CHROME_HEADER",
        "Your Webview Browser",
        required=False,
    )

    print("Identidade Webview Browser aplicada ao checkout Chromium.")
    for image in copied:
        print(f"Ícone instalado: {image.relative_to(src)}")
    print("Nome do produto: Webview Browser")


if __name__ == "__main__":
    main()
