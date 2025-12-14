#!/bin/bash

echo "Compilare DiabetEase..."

mkdir -p bin
javac -d bin \
  -cp "lib/*" \
  -sourcepath src \
  main/diabetease/Main.java \
  main/diabetease/model/*.java \
  main/diabetease/dao/*.java \
  main/diabetease/service/*.java \
  main/diabetease/ui/*.java

if [ $? -eq 0 ]; then
    echo "Compilare reusita!"
    echo "Fisierele .class sunt în: bin/"
else
    echo "Eroare la compilare!"
    exit 1
fi