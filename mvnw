#!/bin/sh
MAVEN_BIN="/c/Users/bikas/OneDrive/Documents/New project 3/tools/apache-maven-3.9.6/bin/mvn"
if [ -x "$MAVEN_BIN" ]; then
  exec "$MAVEN_BIN" "$@"
else
  exec mvn "$@"
fi