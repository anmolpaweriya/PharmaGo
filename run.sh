#!/usr/bin/env bash
# Build and run PharmaGo (requires MySQL Connector/J in lib/)

set -e
cd "$(dirname "$0")"

LIB_JAR=$(ls lib/mysql-connector-j*.jar lib/mysql-connector-java*.jar 2>/dev/null | head -1)

if [ -z "$LIB_JAR" ]; then
  echo "MySQL JDBC driver not found in lib/"
  echo "Download mysql-connector-j-8.x.jar and place it in lib/"
  echo "Example: https://dev.mysql.com/downloads/connector/j/"
  exit 1
fi

mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -cp "$LIB_JAR" -d out @sources.txt
rm -f sources.txt

echo "Starting PharmaGo..."
java -cp "out:$LIB_JAR" com.pharmago.PharmaGoApp
