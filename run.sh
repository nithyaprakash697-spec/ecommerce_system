#!/bin/bash
# Compiles the project and starts the E-commerce System.
# Usage: ./run.sh          (run the program)
#        ./run.sh test     (run the automated tests)
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out $(find src tests -name "*.java")
if [ "$1" = "test" ]; then
    java -Dfile.encoding=UTF-8 -cp out com.ecommerce.TestRunner
else
    java -Dfile.encoding=UTF-8 -cp out com.ecommerce.Main
fi
