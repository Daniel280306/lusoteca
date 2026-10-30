#!/bin/sh
set -e

# O google-java-format usa as classes internas do javac da JVM que o corre, por isso
# cada versao do formatador so funciona numa gama de JDKs: as versoes recentes exigem
# JDK 21+, e as antigas nao correm em JDK 25. Escolhe-se a versao pelo JDK instalado,
# para que o hook de pre-commit funcione em qualquer JDK 17 ou superior.
JAVA_MAJOR=$(java -version 2>&1 | sed -n 's/.*version "\([0-9][0-9]*\).*/\1/p' | head -1)

if [ -z "$JAVA_MAJOR" ] || [ "$JAVA_MAJOR" -lt 17 ]; then
  echo "E preciso um JDK 17 ou superior (encontrado: ${JAVA_MAJOR:-nenhum})." >&2
  exit 1
fi

if [ "$JAVA_MAJOR" -ge 21 ]; then
  VERSION=1.37.0
else
  VERSION=1.25.2
fi

JAR=.cache/google-java-format-$VERSION-all-deps.jar

if [ ! -f "$JAR" ]; then
  mkdir -p .cache
  curl -fsSL -o "$JAR" \
    "https://github.com/google/google-java-format/releases/download/v$VERSION/google-java-format-$VERSION-all-deps.jar"
fi

java -jar "$JAR" --replace "$@"
