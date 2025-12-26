# Configuração Firebase para Notificações Push

## Passo 1: Criar Projeto Firebase

1. Acesse [Firebase Console](https://console.firebase.google.com/)
2. Clique em "Adicionar projeto"
3. Nome: `gemini-convites`
4. Desabilite Google Analytics (opcional)
5. Clique em "Criar projeto"

## Passo 2: Adicionar App Android

1. No Firebase Console, clique em "Adicionar app"
2. Selecione "Android"
3. Preencha:
   - **Nome do pacote**: `com.gemini.convites`
   - **Apelido do app**: `Gemini Convites`
   - **SHA-1 do certificado de debug** (opcional por enquanto)
4. Clique em "Registrar app"

## Passo 3: Baixar google-services.json

1. Na próxima tela, clique em "Baixar google-services.json"
2. Salve o arquivo em: `app/google-services.json`
3. Clique em "Próximo"

## Passo 4: Adicionar Firebase SDK

Já está adicionado no `build.gradle.kts`. Apenas sincronize o projeto:

```bash
./gradlew sync
```

## Passo 5: Obter SHA-1 do Certificado de Debug

Para notificações funcionarem corretamente, você precisa registrar o SHA-1 do seu certificado de debug:

```bash
./gradlew signingReport
```

Copie o SHA-1 da saída.

## Passo 6: Registrar SHA-1 no Firebase

1. No Firebase Console, vá para "Configurações do projeto"
2. Abra a aba "Apps"
3. Clique no seu app Android
4. Em "Certificados de assinatura", adicione o SHA-1
5. Clique em "Salvar"

## Passo 7: Habilitar Cloud Messaging

1. No Firebase Console, vá para "Cloud Messaging"
2. Copie a "Chave de servidor"
3. Guarde para usar no backend

## Passo 8: Configurar Backend para Enviar Notificações

No seu backend (Node.js), instale Firebase Admin SDK:

```bash
npm install firebase-admin
```

Crie um arquivo `firebase-admin.json` com as credenciais do Firebase (baixe em "Configurações do projeto" > "Contas de serviço").

Exemplo de código para enviar notificação:

```typescript
import * as admin from 'firebase-admin';

admin.initializeApp({
  credential: admin.credential.cert(require('./firebase-admin.json'))
});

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
    console.log('Notificação enviada:', response);
  } catch (error) {
    console.error('Erro ao enviar notificação:', error);
  }
}
```

## Passo 9: Salvar FCM Token no Backend

Quando o app inicia, ele recebe um token FCM. Você precisa enviá-lo para o backend:

1. Implemente endpoint no backend:

```typescript
POST /api/user/fcm-token
Headers: { Authorization: "Bearer {token}" }
Body: { fcmToken: string }
Response: { success: boolean }
```

2. O app enviará automaticamente o token ao fazer login

## Passo 10: Agendar Notificações de Expiração

Implemente um job no backend que:

1. Verifica convites que expiram em 7 dias
2. Envia notificação push para cada usuário
3. Executa diariamente

Exemplo com node-cron:

```typescript
import cron from 'node-cron';
import * as admin from 'firebase-admin';

cron.schedule('0 8 * * *', async () => {
  const invitesExpiringIn7Days = await db.query(
    `SELECT u.fcmToken, i.clientName 
     FROM invites i
     JOIN users u ON i.userId = u.id
     WHERE DATE(i.expirationDate) = DATE_ADD(CURDATE(), INTERVAL 7 DAY)
     AND i.status = 'Ativado'`
  );

  for (const row of invitesExpiringIn7Days) {
    await admin.messaging().send({
      notification: {
        title: 'Convite próximo de expirar',
        body: `${row.clientName} expira em 7 dias`,
      },
      token: row.fcmToken,
    });
  }
});
```

## Testando Notificações

### Teste Local

1. Instale o app no emulador/dispositivo
2. Faça login
3. Verifique o token FCM nos logs:

```bash
adb logcat | grep "FCM"
```

4. Envie uma notificação de teste do Firebase Console:
   - Vá para "Cloud Messaging"
   - Clique em "Enviar sua primeira mensagem"
   - Preencha título e mensagem
   - Selecione seu app
   - Clique em "Enviar"

### Teste com cURL

```bash
curl -X POST https://fcm.googleapis.com/fcm/send \
  -H "Authorization: key=SUA_CHAVE_DE_SERVIDOR" \
  -H "Content-Type: application/json" \
  -d '{
    "to": "SEU_FCM_TOKEN",
    "notification": {
      "title": "Teste",
      "body": "Notificação de teste"
    }
  }'
```

## Troubleshooting

### Erro: "google-services.json not found"

- Certifique-se de que o arquivo está em `app/google-services.json`
- Sincronize o projeto: `./gradlew sync`

### Notificações não chegam

1. Verifique se o token FCM está sendo enviado para o backend
2. Verifique se o token está sendo salvo corretamente no banco de dados
3. Teste enviando uma notificação do Firebase Console
4. Verifique os logs do app: `adb logcat | grep "Firebase"`

### Erro: "Permission denied" ao enviar notificação

- Verifique se a chave de servidor está correta
- Verifique se o Firebase Admin SDK está configurado corretamente
- Verifique as permissões do projeto Firebase

## Próximos Passos

1. ✅ Configurar Firebase
2. ✅ Implementar endpoint para salvar FCM token
3. ✅ Implementar job para enviar notificações
4. ✅ Testar notificações
5. ✅ Publicar app na Google Play

## Referências

- [Firebase Console](https://console.firebase.google.com/)
- [Firebase Admin SDK](https://firebase.google.com/docs/admin/setup)
- [Firebase Cloud Messaging](https://firebase.google.com/docs/cloud-messaging)
- [Android Firebase Integration](https://firebase.google.com/docs/android/setup)
