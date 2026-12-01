#!/bin/sh
# Crea el KeyStore para firmar el APK (se ejecuta una sola vez).
keytool -genkeypair -v -keystore ../mastermartini-release.jks -alias mastermartini -keyalg RSA -keysize 2048 -validity 10000
echo
echo "Ahora copia keystore.properties.example como keystore.properties y completa las claves."
