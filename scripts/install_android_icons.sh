#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ARCHIVE="$ROOT_DIR/Webview_Browser_Icones_Android.zip"
TEMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TEMP_DIR"' EXIT

if [[ ! -f "$ARCHIVE" ]]; then
  echo "::error::Arquivo oficial Webview_Browser_Icones_Android.zip não encontrado."
  exit 1
fi

if ! command -v unzip >/dev/null 2>&1; then
  echo "::error::O comando unzip é obrigatório para instalar os ícones."
  exit 1
fi

# A pasta res/ do pacote contém os ícones adaptativos COM o título integrado.
# A variante res_sem_titulo/ não deve ser usada para este aplicativo.
unzip -q "$ARCHIVE" 'res/*' -d "$TEMP_DIR"

SOURCE_RES="$TEMP_DIR/res"
DEST_RES="$ROOT_DIR/app/src/main/res"

for required in \
  mipmap-anydpi-v26/ic_launcher.xml \
  mipmap-anydpi-v26/ic_launcher_round.xml \
  mipmap-anydpi-v33/ic_launcher.xml \
  mipmap-anydpi-v33/ic_launcher_round.xml \
  mipmap-mdpi/ic_launcher.png \
  mipmap-hdpi/ic_launcher.png \
  mipmap-xhdpi/ic_launcher.png \
  mipmap-xxhdpi/ic_launcher.png \
  mipmap-xxxhdpi/ic_launcher.png; do
  if [[ ! -s "$SOURCE_RES/$required" ]]; then
    echo "::error::Ícone obrigatório ausente no pacote oficial: $required"
    exit 1
  fi
done

mkdir -p "$DEST_RES"
cp -R "$SOURCE_RES/." "$DEST_RES/"

# Confirma que os recursos foram copiados para o projeto Android.
test -s "$DEST_RES/mipmap-anydpi-v26/ic_launcher.xml"
test -s "$DEST_RES/mipmap-anydpi-v26/ic_launcher_round.xml"
test -s "$DEST_RES/mipmap-xxxhdpi/ic_launcher_foreground.png"

echo "Ícones adaptativos oficiais COM título instalados em app/src/main/res."
