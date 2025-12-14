#!/bin/bash

echo "Pornire GlucoseMonitor..."
echo ""

java -cp "bin:lib/*" diabetease.Main

if [ $? -ne 0 ]; then
    echo ""
    echo "Eroare la rulare!"
    echo "Verifica daca:"
    echo "  1. MySQL ruleaza: brew services list"
    echo "  2. Baza de date exista: mysql -u root -p"
    echo "  3. Parola e corecta in DatabaseConnection.java"
fi