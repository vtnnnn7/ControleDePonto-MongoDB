#!/bin/bash
# Migra os dados do banco relacional (MySQL/Oracle do trabalho C2) para o MongoDB.
# Exemplo: export DB_SENHA='sua_senha'; ./migrar.sh
cd "$(dirname "$0")" || exit 1
java -cp "out:lib/*" com.controleponto.scripts.MigrarRelacionalParaMongo "$@"
