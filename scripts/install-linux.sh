#!/usr/bin/env bash
set -euo pipefail

RELEASES_URL="${1:-http://192.168.0.234:5005/releases}"
RELEASES_URL="${RELEASES_URL%/}"

for cmd in java curl unzip sha256sum python3; do
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "Erro: comando obrigatório '$cmd' não encontrado no sistema." >&2
    exit 1
  fi
done

XDG_DATA_HOME="${XDG_DATA_HOME:-$HOME/.local/share}"
XDG_CONFIG_HOME="${XDG_CONFIG_HOME:-$HOME/.config}"

BASE_DIR="$XDG_DATA_HOME/gerenciamento-financas"
CURRENT_DIR="$BASE_DIR/current"
PREVIOUS_DIR="$BASE_DIR/previous"
STAGING_DIR="$BASE_DIR/staging"
BIN_DIR="$HOME/.local/bin"
ICONS_DIR="$XDG_DATA_HOME/icons/hicolor/scalable/apps"
APPS_DIR="$XDG_DATA_HOME/applications"
CONFIG_DIR="$XDG_CONFIG_HOME/gerenciamento-financas"

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

echo "Consultando versão mais recente em $RELEASES_URL/latest.json ..."
curl -fsSL "$RELEASES_URL/latest.json" -o "$TMP_DIR/latest.json"

read -r VERSION FILE_NAME EXPECTED_SHA256 DOWNLOAD_URL < <(python3 - "$TMP_DIR/latest.json" "$RELEASES_URL" <<'PY'
import json, sys
with open(sys.argv[1], encoding="utf-8") as f:
    m = json.load(f)
base = sys.argv[2].rstrip("/")
file_name = m.get("fileName", "")
dl = m.get("downloadUrl") or f"{base}/{file_name}"
if not dl.startswith(("http://", "https://")):
    dl = f"{base}/{dl.lstrip('/')}"
print(m["version"], file_name, m.get("sha256", ""), dl)
PY
)

echo "Baixando Gerenciamento de Finanças v$VERSION ($FILE_NAME)..."
ZIP_FILE="$TMP_DIR/$FILE_NAME"
curl -fSL "$DOWNLOAD_URL" -o "$ZIP_FILE"

if [ -n "$EXPECTED_SHA256" ]; then
  ACTUAL_SHA256="$(sha256sum "$ZIP_FILE" | awk '{print $1}')"
  if [ "${ACTUAL_SHA256,,}" != "${EXPECTED_SHA256,,}" ]; then
    echo "Erro: SHA-256 inválido! Esperado: $EXPECTED_SHA256 | Recebido: $ACTUAL_SHA256" >&2
    exit 1
  fi
  echo "Integridade SHA-256 verificada."
fi

mkdir -p "$BASE_DIR" "$BIN_DIR" "$ICONS_DIR" "$APPS_DIR" "$CONFIG_DIR"
rm -rf "$STAGING_DIR"
mkdir -p "$TMP_DIR/extract"
unzip -q "$ZIP_FILE" -d "$TMP_DIR/extract"

ROOT_ENTRY="$(find "$TMP_DIR/extract" -mindepth 1 -maxdepth 1 -type d | head -n 1)"
if [ -n "$ROOT_ENTRY" ] && [ -d "$ROOT_ENTRY/lib" ]; then
  mv "$ROOT_ENTRY" "$STAGING_DIR"
else
  mv "$TMP_DIR/extract" "$STAGING_DIR"
fi

rm -rf "$PREVIOUS_DIR"
if [ -d "$CURRENT_DIR" ]; then
  mv "$CURRENT_DIR" "$PREVIOUS_DIR"
fi
mv "$STAGING_DIR" "$CURRENT_DIR"

LAUNCHER="$CURRENT_DIR/bin/GerenciamentoFinancas"
chmod +x "$LAUNCHER"
ln -sf "$LAUNCHER" "$BIN_DIR/gerenciamento-financas"

curl -fsSL "$RELEASES_URL/main_icon.svg" -o "$ICONS_DIR/gerenciamento-financas.svg" 2>/dev/null || true

cat > "$APPS_DIR/gerenciamento-financas.desktop" <<EOF
[Desktop Entry]
Type=Application
Version=1.0
Name=Gerenciamento de Finanças
Comment=Sistema de Gerenciamento de Finanças
Exec=$LAUNCHER
Icon=gerenciamento-financas
Terminal=false
Categories=Office;Finance;
StartupWMClass=com-santacarolina-GerenciamentoFinancas
EOF

EXAMPLE_MAPPING="$CONFIG_DIR/path-mapping.properties.example"
if [ ! -f "$EXAMPLE_MAPPING" ]; then
  cat > "$EXAMPLE_MAPPING" <<'EOF'
# Mapeamento opcional de caminhos entre servidor Windows e pontos de montagem locais no Linux.
# Para ativar, copie este arquivo para "path-mapping.properties" nesta mesma pasta.
#
# Exemplos (escape ":" e "\" no formato .properties):
# C\:\\Financeiro=/mnt/financeiro
# \\\\192.168.0.234\\Financeiro=/mnt/financeiro
EOF
fi

echo "Gerenciamento de Finanças v$VERSION instalado com sucesso em $CURRENT_DIR"
