# Como Gerar o APK do App Android

## Opção 1: Usando Android Studio (Recomendado)

### Pré-requisitos

1. Instale Android Studio
2. Instale Android SDK 34
3. Instale Kotlin plugin

### Passos

1. Abra Android Studio
2. Clique em "Open an Existing Project"
3. Selecione a pasta gemini-convites-android
4. Aguarde o Gradle sincronizar
5. Vá para Build > Build Bundle(s) / APK(s) > Build APK(s)
6. Aguarde a compilação
7. APK em: app/build/outputs/apk/debug/app-debug.apk

## Opção 2: Linha de Comando

./gradlew assembleDebug

APK em: app/build/outputs/apk/debug/app-debug.apk

## Instalar no Dispositivo

adb install app/build/outputs/apk/debug/app-debug.apk

## Testar

1. Abra o app
2. Faça login
3. Teste funcionalidades
