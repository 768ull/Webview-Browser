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


def replace_grit_message(grd_file: Path, message_name: str, new_text: str, required: bool) -> int:
    source = grd_file.read_text(encoding="utf-8")
    pattern = re.compile(
        r'(<message\\b(?=[^>]*\\bname=["\\']'
        + re.escape(message_name)
        + r'["\\'])[^>]*>)(.*?)(</message>)',
        re.DOTALL,
    )
    updated, count = pattern.subn(
        lambda match: match.group(1) + "\\n    " + new_text + "\\n    " + match.group(3),
        source,
    )
    if required and count == 0:
        raise RuntimeError(f"Não encontrei {message_name} em {grd_file}")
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

    # The upstream chrome_base_module_resources target already includes these
    # five app_icon.png densities. Copy the finished official PNG, which has the
    # product title embedded in the artwork, into those exact resource names.
    icon_dest = src / "chrome" / "android" / "java" / "res_chromium_base"
    copied = []
    for density in DENSITIES:
        image = app_res / f"mipmap-{density}" / "ic_launcher.png"
        destination = icon_dest / f"mipmap-{density}" / "app_icon.png"
        if not image.is_file():
            raise RuntimeError(f"Ícone oficial ausente: {image}")
        destination.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(image, destination)
        copied.append(destination)

    # Chromium's Android manifest points at these two resources. Make both the
    # normal and round launcher entry use the same official, fully composed art.
    base_drawables = src / "chrome" / "android" / "java" / "res_base" / "drawable"
    for filename in ("ic_launcher.xml", "ic_launcher_round.xml"):
        path = base_drawables / filename
        if not path.is_file():
            raise RuntimeError(f"Recurso launcher do Chromium não encontrado: {path}")
        path.write_text(ANDROID_BITMAP_DRAWABLE, encoding="utf-8")

    # The public Chromium browser product name is generated from these GRIT
    # messages, not from an AndroidX/WebView wrapper's application label.
    chromium_strings = src / "chrome" / "app" / "chromium_strings.grd"
    if not chromium_strings.is_file():
        raise RuntimeError(f"Arquivo de identidade Chromium ausente: {chromium_strings}")

    replace_grit_message(chromium_strings, "IDS_PRODUCT_NAME", "Webview Browser", required=True)
    replace_grit_message(chromium_strings, "IDS_SHORT_PRODUCT_NAME", "Webview Browser", required=True)
    replace_grit_message(
        chromium_strings,
        "IDS_APP_MENU_YOUR_CHROME_HEADER",
        "Webview Browser",
        required=False,
    )

    print("Identidade Webview Browser aplicada ao checkout Chromium.")
    print("Ícones customizados:")
    for path in copied:
        print(f"  {path.relative_to(src)}")
    print("Nome do produto: Webview Browser")


if __name__ == "__main__":
    main()
