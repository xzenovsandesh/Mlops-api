#!/usr/bin/env bash
# build.sh - Convenience script to build and run the MLOps API
set -e

echo "========================================"
echo "  MLOps Pipeline Management API"
echo "  JAX-RS / Jersey / Grizzly"
echo "========================================"

# Check Java
if ! command -v java &> /dev/null; then
  echo "ERROR: Java not found. Please install Java 11+."
  exit 1
fi

JAVA_VER=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
echo "Java version detected: $JAVA_VER"

# Check Maven
if ! command -v mvn &> /dev/null; then
  echo "ERROR: Maven not found. Please install Maven 3.6+."
  exit 1
fi

echo "Building project..."
mvn clean package -q

echo ""
echo "Build successful!"
echo "Starting server on http://localhost:8080..."
echo ""
java -jar target/mlops-api-1.0-SNAPSHOT.jar
