#!/bin/bash
# Compila o projeto para a pasta out/ (precisa dos .jar na pasta lib/).
cd "$(dirname "$0")" || exit 1
if ! ls lib/*.jar >/dev/null 2>&1; then
  echo "Nenhum .jar em lib/. Veja o passo 3 do README (driver do MongoDB)."; exit 1
fi
rm -rf out && mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name '*.java') && echo "Compilado com sucesso em out/"
