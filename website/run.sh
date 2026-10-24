#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p build
JDBC="java-reference/mariadb-java-client-3.5.10.jar"
javac -encoding UTF-8 -cp "$JDBC" -d build EcoTechServer.java java-reference/DBManager.java java-reference/Phone.java java-reference/Listing.java java-reference/SustainabilityScore.java java-reference/Main.java
java -cp "build:$JDBC" EcoTechServer
