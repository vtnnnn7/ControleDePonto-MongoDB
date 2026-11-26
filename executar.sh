#!/bin/bash
# Executa o programa principal.
cd "$(dirname "$0")" || exit 1
java -cp "out:lib/*" com.controleponto.Main
