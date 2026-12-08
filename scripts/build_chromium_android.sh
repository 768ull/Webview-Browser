#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CHROMIUM_VERSION="$(tr -d '[:space:]' < "$PROJECT_ROOT/chromium/VERSION")"
CHROMIUM_ROOT="${CHROMIUM_ROOT:-$HOME/chromium}"
DEPOT_TOOLS_DIR="$CHROMIUM_ROOT/depot_tools"
CHROMIUM_SRC_DIR="$CHROMIUM_ROOT/src"
OUT_DIR="$CHROMIUM_SRC_DIR/out/WebviewBrowser"

if [[ "$(uname -s)" != "Linux" || "$(uname -m)" != "x86_64" ]]; then
  echo "::error::A compilação completa do Chromium para Android exige Linux x86-64."
  exit 1
fi

if ! command -v git >/dev/null 2>&1 || ! command -v python3 >/dev/null 2>&1; then
  echo "::error::Git e Python 3 precisam estar instalados no host."
  exit 1
fi

mkdir -p "$CHROMIUM_ROOT"
available_kb="$(df -Pk "$CHROMIUM_ROOT" | awk 'NR==2 {print $4}')"
if [[ -z "$available_kb" || "$available_kb" -lt $((100 * 1024 * 1024)) ]]; then
  echo "::error::O host precisa ter pelo menos 100 GB livres em $CHROMIUM_ROOT."
  exit 1
fi

if [[ ! -d "$DEPOT_TOOLS_DIR/.git" ]]; then
  git clone https://chromium.googlesource.com/chromium/tools/depot_tools.git "$DEPOT_TOOLS_DIR"
fi
export PATH="$DEPOT_TOOLS_DIR:$PATH"
export DEPOT_TOOLS_UPDATE=0

if [[ ! -d "$CHROMIUM_SRC_DIR/.git" ]]; then
  cd "$CHROMIUM_ROOT"
  fetch --nohooks --no-history --with_branch_heads --with_tags android
fi

if [[ ! -d "$CHROMIUM_SRC_DIR/.git" || ! -f "$CHROMIUM_SRC_DIR/DEPS" ]]; then
  echo "::error::O checkout Chromium não foi criado corretamente."
  exit 1
fi

cd "$CHROMIUM_SRC_DIR"
echo "Preparando Chromium $CHROMIUM_VERSION..."
git fetch origin "refs/tags/$CHROMIUM_VERSION:refs/tags/$CHROMIUM_VERSION"
git checkout --detach "$CHROMIUM_VERSION"
gclient sync --with_branch_heads --with_tags -D
gclient runhooks

if [[ "${CHROMIUM_INSTALL_SYSTEM_DEPS:-0}" == "1" ]]; then
  if [[ "$EUID" -eq 0 ]]; then
    ./build/install-build-deps.sh --android
  elif command -v sudo >/dev/null 2>&1; then
    sudo ./build/install-build-deps.sh --android
  else
    echo "::error::Instale uma vez as dependências com: sudo ./build/install-build-deps.sh --android"
    exit 1
  fi
fi

echo "Instalando os ícones oficiais com título..."
bash "$PROJECT_ROOT/scripts/install_android_icons.sh"

echo "Aplicando identidade do Webview Browser ao Chromium..."
python3 "$PROJECT_ROOT/scripts/apply_chromium_branding.py" \
  --chromium-src "$CHROMIUM_SRC_DIR" \
  --app-res "$PROJECT_ROOT/app/src/main/res"

echo "Gerando configuração GN ARM64 / Android API 37..."
gn gen "$OUT_DIR" --args="$(cat "$PROJECT_ROOT/chromium/args.gn")"

echo "Compilando o navegador Chromium completo..."
autoninja -C "$OUT_DIR" chrome_public_apk

APK_PATH="$OUT_DIR/apks/ChromePublic.apk"
if [[ ! -s "$APK_PATH" ]]; then
  APK_PATH="$(find "$OUT_DIR" -type f -name 'ChromePublic.apk' -print -quit)"
fi
if [[ -z "$APK_PATH" || ! -s "$APK_PATH" ]]; then
  echo "::error::O alvo chrome_public_apk terminou sem gerar ChromePublic.apk."
  exit 1
fi

mkdir -p "$PROJECT_ROOT/dist"
cp "$APK_PATH" "$PROJECT_ROOT/dist/WebviewBrowser-unsigned.apk"
printf '%s\n' "$CHROMIUM_VERSION" > "$PROJECT_ROOT/dist/CHROMIUM_VERSION.txt"
test -s "$PROJECT_ROOT/dist/WebviewBrowser-unsigned.apk"

echo "APK Chromium completo gerado: dist/WebviewBrowser-unsigned.apk"
