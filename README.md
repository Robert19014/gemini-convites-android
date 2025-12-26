# Gemini Convites - App Android

Aplicativo Android nativo para gerenciar convites do Gemini com sincronização em tempo real com o backend web.

## Funcionalidades

✅ **Autenticação**
- Login com email/senha
- Persistência de sessão
- Logout seguro

✅ **Gerenciamento de Convites**
- Visualizar todos os convites
- Criar novos convites
- Editar convites existentes
- Deletar convites
- Renovar convites expirados

✅ **Dashboard**
- Estatísticas em tempo real
- Convites ativos
- Convites expirados
- Emails livres
- Vagas disponíveis

✅ **Notificações Push**
- Alertas de convites próximos de expirar
- Notificações de ações realizadas

✅ **Sincronização**
- Dados sincronizados em tempo real com o backend
- Atualização automática ao abrir o app
- Suporte offline básico

## Requisitos

- Android Studio 2023.1 ou superior
- Android SDK 24 (API level 24) ou superior
- Kotlin 1.9+
- Java 11+

## Setup do Projeto

### 1. Clonar o repositório

```bash
git clone <seu-repositorio>
cd gemini-convites-android
```

### 2. Configurar Firebase (para notificações push)

1. Acesse [Firebase Console](https://console.firebase.google.com/)
2. Crie um novo projeto ou use um existente
3. Adicione um app Android ao projeto
4. Baixe o arquivo `google-services.json`
5. Coloque o arquivo em `app/google-services.json`

### 3. Configurar URL do Backend

Edite `src/main/java/com/gemini/convites/api/ApiClient.kt` e configure a URL base:

```kotlin
private const val BASE_URL = "https://seu-dominio.com" // Altere para sua URL
```

### 4. Build do Projeto

```bash
./gradlew build
```

### 5. Executar em um dispositivo/emulador

```bash
./gradlew installDebug
```

## Estrutura do Projeto

```
src/main/java/com/gemini/convites/
├── MainActivity.kt              # Entrada principal do app
├── api/
│   └── ApiClient.kt            # Cliente Retrofit para API
├── data/
│   └── Repository.kt           # Repositório de dados
├── models/
│   └── Models.kt               # Data classes
├── services/
│   └── NotificationService.kt  # Serviço de notificações Firebase
├── ui/
│   ├── LoginScreen.kt          # Tela de login
│   ├── DashboardScreen.kt      # Dashboard com estatísticas
│   └── InvitesListScreen.kt    # Lista de convites
└── viewmodels/
    └── ViewModels.kt           # ViewModels (AuthViewModel, InvitesViewModel)
```

## Fluxo de Autenticação

1. Usuário abre o app
2. Se não estiver autenticado, vê a tela de login
3. Digita email e senha
4. App envia credenciais para o backend
5. Backend retorna token JWT
6. App armazena token localmente (DataStore)
7. Token é enviado em todos os requests subsequentes

## Sincronização em Tempo Real

### Como funciona

1. App carrega dados do backend ao abrir
2. Cada ação (criar, editar, deletar) atualiza o backend
3. Backend retorna dados atualizados
4. UI é atualizada automaticamente
5. Dados são salvos localmente para offline

### Endpoints Utilizados

- `POST /api/auth/login` - Login
- `POST /api/auth/logout` - Logout
- `GET /api/invites/list` - Listar convites
- `GET /api/invites/stats` - Obter estatísticas
- `POST /api/invites/create` - Criar convite
- `PUT /api/invites/{id}` - Atualizar convite
- `DELETE /api/invites/{id}` - Deletar convite
- `POST /api/invites/{id}/renew` - Renovar convite
- `GET /api/seller-emails/list` - Listar emails de vendedor

## Notificações Push

### Configuração

1. Firebase Messaging está integrado
2. Notificações são recebidas em `GeminiNotificationService`
3. Notificações de expiração são agendadas automaticamente

### Tipos de Notificações

- **Convite próximo de expirar**: Enviada quando faltam 7 dias
- **Convite expirado**: Enviada no dia da expiração
- **Ações realizadas**: Confirmação de criação/edição/exclusão

## Build e Deployment

### Gerar APK de Debug

```bash
./gradlew assembleDebug
```

APK será gerado em: `app/build/outputs/apk/debug/app-debug.apk`

### Gerar APK de Release

```bash
./gradlew assembleRelease
```

Você precisará de um keystore assinado. Veja a documentação do Android Studio.

### Publicar na Google Play

1. Gere um APK/Bundle de release assinado
2. Acesse [Google Play Console](https://play.google.com/console)
3. Crie um novo app
4. Faça upload do APK/Bundle
5. Preencha as informações do app
6. Submeta para revisão

## Troubleshooting

### Erro: "Network request failed"

- Verifique se a URL do backend está correta
- Certifique-se de que o backend está rodando
- Verifique as permissões de internet no AndroidManifest.xml

### Erro: "Firebase initialization failed"

- Verifique se o arquivo `google-services.json` está no local correto
- Regenere o arquivo no Firebase Console

### Erro: "Token expired"

- O token JWT expirou
- Faça logout e login novamente
- O app tentará renovar o token automaticamente

## Desenvolvimento

### Adicionar uma nova tela

1. Crie um novo arquivo em `ui/NovaScreen.kt`
2. Implemente a composable
3. Adicione a rota em `MainActivity.kt`
4. Implemente a lógica no ViewModel correspondente

### Adicionar um novo endpoint

1. Adicione o método em `api/ApiClient.kt`
2. Implemente a chamada em `data/Repository.kt`
3. Use no ViewModel

### Testar localmente

Use o emulador do Android Studio ou um dispositivo físico conectado via USB.

## Contribuindo

1. Crie uma branch para sua feature
2. Faça commit das mudanças
3. Faça push para a branch
4. Abra um Pull Request

## Licença

MIT

## Suporte

Para suporte, abra uma issue no repositório ou entre em contato com o desenvolvedor.
