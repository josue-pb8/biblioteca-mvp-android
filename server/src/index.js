require('dotenv').config()

const crypto = require('node:crypto')
const express = require('express')

const {
  db,
  today,
  addDays,
  newId,
  hashPassword,
  verifyPassword,
} = require('./db')
const firebase = require('./firebase')
const { startReminderScheduler } = require('./reminders')

const app = express()
const port = Number(process.env.PORT || 3000)

app.use(express.json())
app.use((req, res, next) => {
  console.log(`${new Date().toISOString()} ${req.method} ${req.originalUrl}`)
  next()
})

function publicUser(user) {
  return {
    id: user.id,
    name: user.name,
    email: user.email,
    role: user.role,
  }
}

function publicLoan(loan) {
  return {
    ...loan,
    renewable: Boolean(loan.renewable),
  }
}

function createSession(userId) {
  const token = crypto.randomUUID()
  db.prepare('INSERT INTO sessions (token, user_id, created_at) VALUES (?, ?, ?)')
    .run(token, userId, new Date().toISOString())
  return token
}

function authenticate(req, res, next) {
  const header = req.headers.authorization || ''
  const token = header.startsWith('Bearer ') ? header.slice(7) : null

  if (!token) {
    return res.status(401).json({ error: 'Token requerido' })
  }

  const user = db
    .prepare(
      `SELECT u.id, u.name, u.email, u.role
         FROM sessions s
         JOIN users u ON u.id = s.user_id
        WHERE s.token = ?`,
    )
    .get(token)

  if (!user) {
    return res.status(401).json({ error: 'Sesión inválida' })
  }

  req.user = user
  req.token = token
  next()
}

function requireLibrarian(req, res, next) {
  if (req.user.role !== 'LIBRARIAN') {
    return res.status(403).json({ error: 'Requiere rol de bibliotecario' })
  }
  next()
}

function addDaysTo(dateText, days) {
  const date = new Date(`${dateText}T00:00:00Z`)
  date.setUTCDate(date.getUTCDate() + days)
  return date.toISOString().slice(0, 10)
}

function bookPayload(body, id) {
  return {
    id: id || body.id || newId('b'),
    title: String(body.title || '').trim(),
    author: String(body.author || '').trim(),
    category: String(body.category || '').trim(),
    isbn: String(body.isbn || '').trim(),
    synopsis: String(body.synopsis || '').trim(),
    available_copies: Number(body.available_copies ?? body.availableCopies ?? 0),
    total_copies: Number(body.total_copies ?? body.totalCopies ?? 0),
  }
}

app.get('/', (req, res) => {
  res.json({
    name: 'BiblioApp API',
    version: '1.0.0',
    endpoints: [
      'POST /auth/login',
      'POST /auth/register',
      'POST /contact',
      'POST /devices',
      'DELETE /devices',
      'GET /books',
      'POST /loans',
      'POST /reservations',
    ],
  })
})

app.get('/health', (req, res) => {
  res.json({ status: 'ok', time: new Date().toISOString() })
})

app.post('/auth/login', (req, res) => {
  const { email, password } = req.body || {}

  if (!email || !password) {
    return res.status(400).json({ error: 'Correo y contraseña requeridos' })
  }

  const user = db.prepare('SELECT * FROM users WHERE email = ?').get(email)
  if (!user || !verifyPassword(password, user.password_hash)) {
    return res.status(401).json({ error: 'Credenciales inválidas' })
  }

  const token = createSession(user.id)
  res.json({ token, user: publicUser(user) })
})

app.post('/auth/register', (req, res) => {
  const { name, email, password } = req.body || {}

  if (!name || !email || !password) {
    return res.status(400).json({ error: 'Nombre, correo y contraseña requeridos' })
  }

  const exists = db.prepare('SELECT id FROM users WHERE email = ?').get(email)
  if (exists) {
    return res.status(409).json({ error: 'El correo ya está registrado' })
  }

  const id = newId('u')
  db.prepare(
    'INSERT INTO users (id, name, email, password_hash, role) VALUES (?, ?, ?, ?, ?)',
  ).run(id, name, email, hashPassword(password), 'READER')

  const user = db.prepare('SELECT * FROM users WHERE id = ?').get(id)
  const token = createSession(id)
  res.status(201).json({ token, user: publicUser(user) })
})

app.post('/contact', (req, res) => {
  const { name, email, subject, message } = req.body || {}

  if (!name || !email || !subject || !message) {
    return res.status(400).json({ error: 'Todos los campos son requeridos' })
  }

  db.prepare(
    `INSERT INTO contact_messages (id, name, email, subject, message, created_at)
     VALUES (?, ?, ?, ?, ?, ?)`,
  ).run(newId('c'), name, email, subject, message, new Date().toISOString())

  res.status(201).json({ ok: true })
})

app.post('/devices', authenticate, (req, res) => {
  const { token, platform } = req.body || {}

  if (!token) {
    return res.status(400).json({ error: 'Token requerido' })
  }

  db.prepare(
    `INSERT INTO devices (token, user_id, platform, updated_at)
     VALUES (?, ?, ?, ?)
     ON CONFLICT(token) DO UPDATE SET
       user_id = excluded.user_id,
       platform = excluded.platform,
       updated_at = excluded.updated_at`,
  ).run(
    String(token),
    req.user.id,
    String(platform || 'android'),
    new Date().toISOString(),
  )

  res.status(201).json({ ok: true })
})

app.delete('/devices', authenticate, (req, res) => {
  const token = req.query.token

  if (!token) {
    return res.status(400).json({ error: 'Token requerido' })
  }

  db.prepare('DELETE FROM devices WHERE token = ? AND user_id = ?')
    .run(String(token), req.user.id)

  res.status(204).send()
})

app.post('/devices/test', authenticate, async (req, res) => {
  if (!firebase.isEnabled()) {
    return res.status(503).json({
      error: 'FCM no está configurado en el servidor',
    })
  }

  const tokens = db
    .prepare('SELECT token FROM devices WHERE user_id = ?')
    .all(req.user.id)
    .map((row) => row.token)

  if (tokens.length === 0) {
    return res.status(404).json({ error: 'No hay dispositivos registrados' })
  }

  try {
    const result = await firebase.sendToTokens(tokens, {
      type: 'TEST',
      title: 'Prueba BiblioApp',
      body: 'Las notificaciones push están funcionando.',
    })

    for (const token of result.invalidTokens) {
      db.prepare('DELETE FROM devices WHERE token = ?').run(token)
    }

    res.json(result)
  } catch (error) {
    res.status(500).json({ error: error.message })
  }
})

app.get('/books', authenticate, (req, res) => {
  res.json(db.prepare('SELECT * FROM books ORDER BY title').all())
})

app.get('/books/:id', authenticate, (req, res) => {
  const book = db.prepare('SELECT * FROM books WHERE id = ?').get(req.params.id)
  if (!book) {
    return res.status(404).json({ error: 'Libro no encontrado' })
  }
  res.json(book)
})

app.post('/books', authenticate, requireLibrarian, (req, res) => {
  const book = bookPayload(req.body || {})

  if (!book.title || !book.author) {
    return res.status(400).json({ error: 'Título y autor requeridos' })
  }

  db.prepare(
    `INSERT INTO books
      (id, title, author, category, isbn, synopsis, available_copies, total_copies)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
  ).run(
    book.id, book.title, book.author, book.category, book.isbn, book.synopsis,
    book.available_copies, book.total_copies,
  )

  res.status(201).json(book)
})

app.put('/books/:id', authenticate, requireLibrarian, (req, res) => {
  const existing = db.prepare('SELECT * FROM books WHERE id = ?').get(req.params.id)
  if (!existing) {
    return res.status(404).json({ error: 'Libro no encontrado' })
  }

  const book = bookPayload(req.body || {}, req.params.id)
  db.prepare(
    `UPDATE books
        SET title = ?, author = ?, category = ?, isbn = ?, synopsis = ?,
            available_copies = ?, total_copies = ?
      WHERE id = ?`,
  ).run(
    book.title, book.author, book.category, book.isbn, book.synopsis,
    book.available_copies, book.total_copies, book.id,
  )

  res.json(book)
})

app.delete('/books/:id', authenticate, requireLibrarian, (req, res) => {
  const result = db.prepare('DELETE FROM books WHERE id = ?').run(req.params.id)
  res.status(result.changes > 0 ? 204 : 404).send()
})

app.get('/loans', authenticate, (req, res) => {
  const loans = req.user.role === 'LIBRARIAN'
    ? db.prepare('SELECT * FROM loans ORDER BY due_date ASC').all()
    : db.prepare('SELECT * FROM loans WHERE user_id = ? ORDER BY due_date ASC').all(req.user.id)
  res.json(loans.map(publicLoan))
})

app.post('/loans', authenticate, (req, res) => {
  const bookId = (req.body || {}).bookId
  const book = db.prepare('SELECT * FROM books WHERE id = ?').get(bookId)

  if (!book) {
    return res.status(404).json({ error: 'Libro no encontrado' })
  }

  if (book.available_copies <= 0) {
    return res.status(409).json({ error: 'No hay ejemplares disponibles' })
  }

  const loan = {
    id: newId('l'),
    book_id: book.id,
    book_title: book.title,
    user_id: req.user.id,
    loan_date: today(),
    due_date: addDays(14),
    return_date: null,
    status: 'ACTIVE',
    renewable: 1,
  }

  db.prepare(
    `INSERT INTO loans
      (id, book_id, book_title, user_id, loan_date, due_date, return_date, status, renewable)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
  ).run(
    loan.id, loan.book_id, loan.book_title, loan.user_id, loan.loan_date,
    loan.due_date, loan.return_date, loan.status, loan.renewable,
  )

  db.prepare('UPDATE books SET available_copies = available_copies - 1 WHERE id = ?')
    .run(book.id)

  res.status(201).json(publicLoan(loan))
})

app.post('/loans/:id/renew', authenticate, (req, res) => {
  const loan = db.prepare('SELECT * FROM loans WHERE id = ?').get(req.params.id)

  if (!loan) {
    return res.status(404).json({ error: 'Préstamo no encontrado' })
  }

  if (req.user.role !== 'LIBRARIAN' && loan.user_id !== req.user.id) {
    return res.status(403).json({ error: 'No autorizado' })
  }

  if (loan.status !== 'ACTIVE' || !loan.renewable) {
    return res.status(409).json({ error: 'El préstamo no es renovable' })
  }

  const dueDate = addDaysTo(loan.due_date, 7)
  db.prepare('UPDATE loans SET due_date = ? WHERE id = ?').run(dueDate, loan.id)

  res.json(publicLoan({ ...loan, due_date: dueDate }))
})

app.post('/loans/:id/return', authenticate, (req, res) => {
  const loan = db.prepare('SELECT * FROM loans WHERE id = ?').get(req.params.id)

  if (!loan) {
    return res.status(404).json({ error: 'Préstamo no encontrado' })
  }

  if (req.user.role !== 'LIBRARIAN' && loan.user_id !== req.user.id) {
    return res.status(403).json({ error: 'No autorizado' })
  }

  if (loan.status === 'RETURNED') {
    return res.status(409).json({ error: 'El préstamo ya fue devuelto' })
  }

  const returnDate = today()
  db.prepare(
    "UPDATE loans SET status = 'RETURNED', return_date = ?, renewable = 0 WHERE id = ?",
  ).run(returnDate, loan.id)

  const book = db.prepare('SELECT * FROM books WHERE id = ?').get(loan.book_id)
  if (book) {
    const available = Math.min(book.available_copies + 1, book.total_copies)
    db.prepare('UPDATE books SET available_copies = ? WHERE id = ?')
      .run(available, book.id)
  }

  res.json(publicLoan({ ...loan, status: 'RETURNED', return_date: returnDate, renewable: 0 }))
})

app.get('/reservations', authenticate, (req, res) => {
  const reservations = req.user.role === 'LIBRARIAN'
    ? db.prepare('SELECT * FROM reservations ORDER BY created_at DESC').all()
    : db.prepare('SELECT * FROM reservations WHERE user_id = ? ORDER BY created_at DESC').all(req.user.id)
  res.json(reservations)
})

app.post('/reservations', authenticate, (req, res) => {
  const bookId = (req.body || {}).bookId
  const book = db.prepare('SELECT * FROM books WHERE id = ?').get(bookId)

  if (!book) {
    return res.status(404).json({ error: 'Libro no encontrado' })
  }

  const reservation = {
    id: newId('r'),
    book_id: book.id,
    book_title: book.title,
    user_id: req.user.id,
    status: 'PENDING',
    created_at: today(),
  }

  db.prepare(
    `INSERT INTO reservations (id, book_id, book_title, user_id, status, created_at)
     VALUES (?, ?, ?, ?, ?, ?)`,
  ).run(
    reservation.id, reservation.book_id, reservation.book_title,
    reservation.user_id, reservation.status, reservation.created_at,
  )

  res.status(201).json(reservation)
})

app.delete('/reservations/:id', authenticate, (req, res) => {
  const reservation = db.prepare('SELECT * FROM reservations WHERE id = ?')
    .get(req.params.id)

  if (!reservation) {
    return res.status(404).json({ error: 'Reserva no encontrada' })
  }

  if (req.user.role !== 'LIBRARIAN' && reservation.user_id !== req.user.id) {
    return res.status(403).json({ error: 'No autorizado' })
  }

  db.prepare('DELETE FROM reservations WHERE id = ?').run(reservation.id)
  res.status(204).send()
})

app.use((err, req, res, next) => {
  console.error(err)
  res.status(500).json({ error: 'Error interno del servidor' })
})

app.listen(port, '0.0.0.0', () => {
  console.log(`BiblioApp API escuchando en http://0.0.0.0:${port}`)
  startReminderScheduler()
})
