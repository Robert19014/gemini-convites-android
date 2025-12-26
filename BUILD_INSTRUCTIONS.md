# Instruções de Build - GitHub Actions

## Como Compilar o APK

### Passo 1: Fork do Repositório

1. Acesse: https://github.com/Robert19014/gemini-convites-android
2. Clique em "Fork" (canto superior direito)
3. Aguarde a cópia ser criada

### Passo 2: Ativar GitHub Actions

1. Vá para a aba "Actions" do seu repositório
2. Clique em "I understand my workflows, go ahead and enable them"

### Passo 3: Executar o Build

#### Opção A: Via Push (Automático)

1. Faça qualquer alteração no código
2. Commit e push para main
3. GitHub Actions compila automaticamente

#### Opção B: Manual (Recomendado)

1. Vá para a aba "Actions"
2. Selecione "Build APK"
3. Clique em "Run workflow"
4. Selecione a branch (main)
5. Clique em "Run workflow"

### Passo 4: Baixar o APK

1. Aguarde 10-15 minutos
2. Quando terminar, vá para a aba "Actions"
3. Clique no workflow que rodou
4. Scroll down até "Artifacts"
5. Clique em "app-debug" para baixar

### Passo 5: Instalar no Celular

```bash
adb install app-debug.apk
```

Ou:

1. Conecte o celular via USB
2. Copie o arquivo para Downloads
3. Abra o gerenciador de arquivos
4. Toque no APK
5. Clique em "Instalar"

## Troubleshooting

### Build falha com "Gradle sync failed"

- Verifique se `build.gradle.kts` está correto
- Verifique se `settings.gradle.kts` existe

### APK não aparece em Artifacts

- Aguarde mais tempo (até 15 minutos)
- Verifique os logs do workflow
- Clique no job "build" para ver detalhes

### Erro ao instalar APK

- Ative "Instalar de fontes desconhecidas"
- Desinstale versão antiga: `adb uninstall com.gemini.convites`
- Reinstale: `adb install app-debug.apk`

## Modificar o Código

1. Clone seu fork localmente:
```bash
git clone https://github.com/SEU_USUARIO/gemini-convites-android.git
cd gemini-convites-android
```

2. Faça alterações nos arquivos

3. Commit e push:
```bash
git add .
git commit -m "Descrição das mudanças"
git push origin main
```

4. GitHub Actions compila automaticamente

## Próximos Passos

- Adicionar mais funcionalidades
- Mudar design/cores
- Gerar versão de produção (release)
- Publicar na Google Play

Qualquer dúvida, abra uma issue!
