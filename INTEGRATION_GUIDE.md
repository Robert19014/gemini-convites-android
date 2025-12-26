# Guia de Integração - App Android com Backend

Este documento descreve como integrar o app Android com o backend existente do Gemini Convites.

## Pré-requisitos

- Backend rodando em `https://seu-dominio.com`
- Endpoints API implementados conforme especificado
- Firebase configurado para notificações push

## Configuração Inicial

### 1. Atualizar URL do Backend

Edite `src/main/java/com/gemini/convites/api/ApiClient.kt`:

```kotlin
private const val BASE_URL = "https://seu-dominio.com"
```

### 2. Configurar Firebase

1. Baixe `google-services.json` do Firebase Console
2. Coloque em `app/google-services.json`
3. Certifique-se de que o Firebase está habilitado no `build.gradle`

### 3. Implementar Endpoints Faltantes no Backend

Se algum endpoint não estiver implementado, adicione ao backend:

#### Login

```typescript
POST /api/auth/login
Body: { email: string, password: string }
Response: { success: boolean, user?: User, token?: string }
```

#### Logout

```typescript
POST /api/auth/logout
Headers: { Authorization: "Bearer {token}" }
Response: { success: boolean }
```

#### Listar Convites

```typescript
GET /api/invites/list?page=1&limit=50&status=Ativado&search=email
Headers: { Authorization: "Bearer {token}" }
Response: { invites: Invite[], total: number, page: number, totalPages: number }
```

#### Obter Estatísticas

```typescript
GET /api/invites/stats
Headers: { Authorization: "Bearer {token}" }
Response: { active: number, expired: number, archived: number, freeEmails: number, availableSlots: number }
```

#### Criar Convite

```typescript
POST /api/invites/create
Headers: { Authorization: "Bearer {token}" }
Body: { 
  sellerEmailId: number,
  sellerEmail: string,
  clientName: string,
  clientEmail: string,
  sentDate: string,
  expirationDays?: number
}
Response: { success: boolean, id?: number, error?: string }
```

#### Atualizar Convite

```typescript
PUT /api/invites/{id}
Headers: { Authorization: "Bearer {token}" }
Body: { 
  clientName?: string,
  clientEmail?: string,
  status?: string
}
Response: { success: boolean, error?: string }
```

#### Deletar Convite

```typescript
DELETE /api/invites/{id}
Headers: { Authorization: "Bearer {token}" }
Response: { success: boolean, error?: string }
```

#### Renovar Convite

```typescript
POST /api/invites/{id}/renew
Headers: { Authorization: "Bearer {token}" }
Response: { success: boolean, newExpirationDate?: string, error?: string }
```

#### Histórico de Renovações

```typescript
GET /api/invites/{id}/history
Headers: { Authorization: "Bearer {token}" }
Response: RenewalHistory[]
```

#### Listar Emails de Vendedor

```typescript
GET /api/seller-emails/list
Headers: { Authorization: "Bearer {token}" }
Response: SellerEmail[]
```

#### Criar Email de Vendedor

```typescript
POST /api/seller-emails/create
Headers: { Authorization: "Bearer {token}" }
Body: { email: string }
Response: { success: boolean, id?: number, error?: string }
```

## Autenticação

### Fluxo de Token

1. Usuário faz login com email/senha
2. Backend retorna JWT token
3. App armazena token em DataStore (criptografado)
4. Token é enviado em `Authorization: Bearer {token}` em todos os requests
5. Se token expirar, app solicita novo login

### Implementar Renovação de Token (Opcional)

Se seu backend suporta refresh tokens:

1. Adicione endpoint `POST /api/auth/refresh`
2. Implemente em `Repository.kt`:

```kotlin
suspend fun refreshToken(): Result<String> = try {
    val oldToken = getToken()
    val response = api.refreshToken("Bearer $oldToken")
    if (response.success && response.token != null) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = response.token
        }
        Result.success(response.token)
    } else {
        Result.failure(Exception("Token refresh failed"))
    }
} catch (e: Exception) {
    Result.failure(e)
}
```

## Notificações Push

### Configurar Firebase Cloud Messaging

1. No Firebase Console, vá para "Cloud Messaging"
2. Gere uma chave de servidor
3. Use a chave para enviar notificações do backend

### Enviar Notificação do Backend

```typescript
// Exemplo com Node.js
import * as admin from 'firebase-admin';

admin.initializeApp();

async function sendNotification(deviceToken: string, title: string, body: string) {
  const message = {
    notification: {
      title,
      body,
    },
    token: deviceToken,
  };

  try {
    const response = await admin.messaging().send(message);
    console.log('Notification sent:', response);
  } catch (error) {
    console.error('Error sending notification:', error);
  }
}
```

### Agendar Notificações de Expiração

Implemente um job no backend que:

1. Verifica convites que expiram em 7 dias
2. Envia notificação push para cada usuário
3. Executa diariamente (ex: 8:00 AM)

```typescript
// Exemplo com node-cron
import cron from 'node-cron';

cron.schedule('0 8 * * *', async () => {
  const invitesExpiringIn7Days = await db.query(
    'SELECT * FROM invites WHERE expirationDate = DATE_ADD(CURDATE(), INTERVAL 7 DAY) AND status = "Ativado"'
  );

  for (const invite of invitesExpiringIn7Days) {
    const user = await db.query('SELECT * FROM users WHERE id = ?', [invite.userId]);
    await sendNotification(
      user.fcmToken,
      'Convite próximo de expirar',
      `${invite.clientName} expira em 7 dias`
    );
  }
});
```

## Armazenar FCM Token no Backend

Quando o app recebe um novo FCM token, deve enviá-lo para o backend:

1. Implemente endpoint no backend:

```typescript
POST /api/user/fcm-token
Headers: { Authorization: "Bearer {token}" }
Body: { token: string }
Response: { success: boolean }
```

2. Implemente em `Repository.kt`:

```kotlin
suspend fun updateFcmToken(token: String): Result<Unit> = try {
    val authToken = getToken() ?: return Result.failure(Exception("Not authenticated"))
    val response = api.updateFcmToken("Bearer $authToken", UpdateFcmTokenRequest(token))
    Result.success(Unit)
} catch (e: Exception) {
    Result.failure(e)
}
```

3. Chame em `MainActivity.kt`:

```kotlin
FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
    if (task.isSuccessful) {
        val token = task.result
        // Send to backend
        viewModelScope.launch {
            repository.updateFcmToken(token)
        }
    }
}
```

## Sincronização em Tempo Real

### Implementar WebSocket (Opcional)

Para atualizações em tempo real sem polling:

1. Adicione dependência:

```gradle
implementation 'org.java-websocket:Java-WebSocket:1.5.4'
```

2. Implemente cliente WebSocket em `data/WebSocketClient.kt`

3. Conecte ao backend WebSocket

## Tratamento de Erros

### Erros Comuns

| Erro | Causa | Solução |
|------|-------|--------|
| 401 Unauthorized | Token inválido/expirado | Fazer logout e login novamente |
| 400 Bad Request | Dados inválidos | Validar dados antes de enviar |
| 403 Forbidden | Sem permissão | Verificar role do usuário |
| 404 Not Found | Recurso não existe | Verificar ID do recurso |
| 500 Server Error | Erro no backend | Verificar logs do servidor |

### Implementar Retry Logic

```kotlin
suspend fun <T> retryWithExponentialBackoff(
    maxRetries: Int = 3,
    delayMs: Long = 1000,
    block: suspend () -> Result<T>
): Result<T> {
    var currentDelay = delayMs
    repeat(maxRetries) {
        val result = block()
        if (result.isSuccess) return result
        
        if (it < maxRetries - 1) {
            delay(currentDelay)
            currentDelay *= 2
        }
    }
    return Result.failure(Exception("Max retries exceeded"))
}
```

## Testing

### Testar Endpoints Localmente

Use Postman ou cURL:

```bash
# Login
curl -X POST http://localhost:3000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password"}'

# Listar convites
curl -X GET http://localhost:3000/api/invites/list \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Testar no Emulador Android

1. Configure o emulador para acessar localhost:
   ```bash
   adb reverse tcp:3000 tcp:3000
   ```

2. Use `http://10.0.2.2:3000` como URL base (IP especial para localhost no emulador)

## Deployment

### Gerar APK para Teste

```bash
./gradlew assembleDebug
```

### Gerar APK para Produção

```bash
./gradlew assembleRelease
```

### Publicar na Google Play

Veja [Publish your app](https://developer.android.com/studio/publish)

## Monitoramento

### Logs

Verifique logs do app:

```bash
adb logcat | grep "GeminiConvites"
```

### Crashlytics (Opcional)

Integre Firebase Crashlytics para monitorar crashes:

```gradle
implementation 'com.google.firebase:firebase-crashlytics-ktx'
```

## Suporte

Para dúvidas sobre integração, consulte:

- [Documentação Android](https://developer.android.com/)
- [Firebase Documentation](https://firebase.google.com/docs)
- [Retrofit Documentation](https://square.github.io/retrofit/)
