#!/bin/sh
# Lance TileQuest sous Linux et macOS : ./run.sh

# On se place dans le dossier du projet
cd "$(dirname "$0")" || exit 1

# Comme Gradle : le Java de JAVA_HOME passe avant celui du PATH
if [ -n "$JAVA_HOME" ]; then
    PATH="$JAVA_HOME/bin:$PATH"
fi

# Lit le numéro de version de Java, par exemple 17
VERSION=$(java -version 2>&1 | sed -n 's/.* version "\([0-9]*\).*/\1/p')

if [ -z "$VERSION" ]; then
    echo "Java est introuvable. Installe Java 17 : https://adoptium.net"
    exit 1
fi
if [ "$VERSION" -lt 17 ]; then
    echo "Ton Java est trop ancien. Installe Java 17 : https://adoptium.net"
    exit 1
fi

sh ./gradlew lwjgl3:run
