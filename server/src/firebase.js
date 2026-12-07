const fs = require('node:fs')

let messaging = null
let enabled = false

function initializeFirebase() {
  const credentials = process.env.FIREBASE_SERVICE_ACCOUNT

  if (!credentials && !process.env.GOOGLE_APPLICATION_CREDENTIALS) {
    console.log(
      'FCM deshabilitado: define FIREBASE_SERVICE_ACCOUNT (ruta al JSON o JSON en línea) ' +
      'o GOOGLE_APPLICATION_CREDENTIALS.',
    )
    return
  }

  try {
    const admin = require('firebase-admin')
    const options = {}

    if (credentials) {
      const serviceAccount = fs.existsSync(credentials)
        ? JSON.parse(fs.readFileSync(credentials, 'utf8'))
        : JSON.parse(credentials)
      options.credential = admin.credential.cert(serviceAccount)
    }

    if (admin.apps.length === 0) {
      admin.initializeApp(options)
    }

    messaging = admin.messaging()
    enabled = true
    console.log('FCM habilitado para recordatorios push.')
  } catch (error) {
    console.error(`No se pudo inicializar FCM: ${error.message}`)
  }
}

function isEnabled() {
  return enabled && messaging !== null
}

async function sendToTokens(tokens, data) {
  if (!isEnabled() || tokens.length === 0) {
    return { successCount: 0, failureCount: 0, invalidTokens: [] }
  }

  const response = await messaging.sendEachForMulticast({
    tokens,
    data,
    android: {
      priority: 'high',
    },
  })

  const invalidTokens = []
  response.responses.forEach((result, index) => {
    if (result.success) {
      return
    }

    const code = result.error?.code
    if (
      code === 'messaging/registration-token-not-registered' ||
      code === 'messaging/invalid-registration-token' ||
      code === 'messaging/invalid-argument'
    ) {
      invalidTokens.push(tokens[index])
    }
  })

  return {
    successCount: response.successCount,
    failureCount: response.failureCount,
    invalidTokens,
  }
}

initializeFirebase()

module.exports = {
  isEnabled,
  sendToTokens,
}
