@echo off
REM Crea el KeyStore para firmar el APK (se ejecuta una sola vez).
REM Requiere keytool (viene con el JDK de Android Studio: ...\Android Studio\jbr\bin).
keytool -genkeypair -v -keystore ..\mastermartini-release.jks -alias mastermartini -keyalg RSA -keysize 2048 -validity 10000
echo.
echo Ahora copia keystore.properties.example como keystore.properties y completa las claves.
