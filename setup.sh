#!/bin/sh
# Instala os hooks de pre-commit. Basta correr uma vez depois do clone.
set -e

if ! command -v java >/dev/null 2>&1; then
  echo "Java nao encontrado: instalem um JDK 17 ou superior." >&2
  exit 1
fi

if ! command -v pre-commit >/dev/null 2>&1; then
  pipx install pre-commit || pip install --user pre-commit
  export PATH="$HOME/.local/bin:$PATH"
fi

pre-commit install
