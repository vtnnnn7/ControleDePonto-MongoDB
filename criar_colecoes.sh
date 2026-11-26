#!/bin/bash
# Script de criacao das colecoes (use --recriar para apagar e criar do zero).
cd "$(dirname "$0")" || exit 1
java -cp "out:lib/*" com.controleponto.scripts.CriarColecoes "$@"
