const cron = require('node-cron')

const { db, today, addDays } = require('./db')
const firebase = require('./firebase')

function tokensForUser(userId) {
  return db
    .prepare('SELECT token FROM devices WHERE user_id = ?')
    .all(userId)
    .map((row) => row.token)
}

async function sendDueReminders() {
  if (!firebase.isEnabled()) {
    console.log('Recordatorios push omitidos: FCM no está configurado.')
    return { sent: 0 }
  }

  const todayText = today()
  const soonText = addDays(2)
  const loans = db
    .prepare(
      `SELECT * FROM loans
        WHERE status = 'ACTIVE'
          AND due_date IN (?, ?)`,
    )
    .all(soonText, todayText)

  let sent = 0

  for (const loan of loans) {
    const tokens = tokensForUser(loan.user_id)
    if (tokens.length === 0) {
      continue
    }

    const isToday = loan.due_date === todayText
    const type = isToday ? 'DUE_TODAY' : 'TWO_DAYS_BEFORE'
    const title = isToday ? 'Vence hoy' : 'Devolución próxima'
    const body = isToday
      ? `«${loan.book_title}» debe devolverse hoy.`
      : `«${loan.book_title}» vence el ${loan.due_date}. Tienes 2 días para devolverlo.`

    const result = await firebase.sendToTokens(tokens, {
      type,
      loanId: loan.id,
      dueDate: loan.due_date,
      bookTitle: loan.book_title,
      title,
      body,
    })

    sent += result.successCount

    for (const token of result.invalidTokens) {
      db.prepare('DELETE FROM devices WHERE token = ?').run(token)
    }

    console.log(
      `Recordatorio ${type} para ${loan.user_id} (${loan.book_title}): ` +
      `${result.successCount} enviados, ${result.failureCount} fallidos.`,
    )
  }

  return { sent }
}

function startReminderScheduler() {
  const timezone = process.env.TZ || 'America/Mexico_City'

  cron.schedule(
    '0 9 * * *',
    () => {
      sendDueReminders().catch((error) => {
        console.error(`Error al enviar recordatorios: ${error.message}`)
      })
    },
    { timezone },
  )

  console.log(`Recordatorios push programados a las 09:00 (${timezone}).`)
}

module.exports = {
  sendDueReminders,
  startReminderScheduler,
}
