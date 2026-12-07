const crypto = require('node:crypto')
const path = require('node:path')
const { DatabaseSync } = require('node:sqlite')

const dbPath = process.env.DB_PATH || path.join(__dirname, '..', 'biblio.sqlite')
const db = new DatabaseSync(dbPath)

db.exec(`
  PRAGMA journal_mode = WAL;

  CREATE TABLE IF NOT EXISTS users (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'READER'
  );

  CREATE TABLE IF NOT EXISTS sessions (
    token TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    created_at TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
  );

  CREATE TABLE IF NOT EXISTS books (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    author TEXT NOT NULL,
    category TEXT NOT NULL DEFAULT '',
    isbn TEXT NOT NULL DEFAULT '',
    synopsis TEXT NOT NULL DEFAULT '',
    available_copies INTEGER NOT NULL DEFAULT 0,
    total_copies INTEGER NOT NULL DEFAULT 0
  );

  CREATE TABLE IF NOT EXISTS loans (
    id TEXT PRIMARY KEY,
    book_id TEXT NOT NULL,
    book_title TEXT NOT NULL DEFAULT '',
    user_id TEXT NOT NULL,
    loan_date TEXT NOT NULL,
    due_date TEXT NOT NULL,
    return_date TEXT,
    status TEXT NOT NULL DEFAULT 'ACTIVE',
    renewable INTEGER NOT NULL DEFAULT 1
  );

  CREATE TABLE IF NOT EXISTS reservations (
    id TEXT PRIMARY KEY,
    book_id TEXT NOT NULL,
    book_title TEXT NOT NULL DEFAULT '',
    user_id TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'PENDING',
    created_at TEXT NOT NULL
  );

  CREATE TABLE IF NOT EXISTS contact_messages (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL,
    subject TEXT NOT NULL,
    message TEXT NOT NULL,
    created_at TEXT NOT NULL
  );

  CREATE TABLE IF NOT EXISTS devices (
    token TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    platform TEXT NOT NULL DEFAULT 'android',
    updated_at TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
  );

  CREATE INDEX IF NOT EXISTS idx_devices_user_id ON devices(user_id);
`)

function today() {
  return new Date().toISOString().slice(0, 10)
}

function addDays(days) {
  const date = new Date()
  date.setDate(date.getDate() + days)
  return date.toISOString().slice(0, 10)
}

function newId(prefix) {
  return `${prefix}-${crypto.randomUUID().slice(0, 8)}`
}

function hashPassword(password, salt = crypto.randomBytes(16).toString('hex')) {
  const hash = crypto.scryptSync(password, salt, 64).toString('hex')
  return `${salt}:${hash}`
}

function verifyPassword(password, stored) {
  const [salt, hash] = stored.split(':')
  if (!salt || !hash) return false
  const candidate = crypto.scryptSync(password, salt, 64)
  const expected = Buffer.from(hash, 'hex')
  return expected.length === candidate.length && crypto.timingSafeEqual(expected, candidate)
}

function seed() {
  const userCount = db.prepare('SELECT COUNT(*) AS count FROM users').get().count

  if (userCount === 0) {
    const insertUser = db.prepare(
      'INSERT INTO users (id, name, email, password_hash, role) VALUES (?, ?, ?, ?, ?)',
    )
    insertUser.run('u1', 'Lector Demo', 'lector@biblio.app', hashPassword('1234'), 'READER')
    insertUser.run('u2', 'Bibliotecario', 'admin@biblio.app', hashPassword('1234'), 'LIBRARIAN')
  }

  const bookCount = db.prepare('SELECT COUNT(*) AS count FROM books').get().count

  if (bookCount === 0) {
    const insertBook = db.prepare(
      `INSERT INTO books
        (id, title, author, category, isbn, synopsis, available_copies, total_copies)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
    )
    insertBook.run(
      'b1', 'Clean Architecture', 'Robert C. Martin', 'Ingeniería',
      '9780134494166', 'Guía para diseñar software mantenible.', 2, 3,
    )
    insertBook.run(
      'b2', 'Kotlin in Action', 'Dmitry Jemerov', 'Programación',
      '9781617293290', 'Kotlin práctico para desarrolladores.', 0, 2,
    )
    insertBook.run(
      'b3', 'El nombre del viento', 'Patrick Rothfuss', 'Fantasía',
      '9788401352836', 'La historia de Kvothe.', 1, 1,
    )
    insertBook.run(
      'b4', 'Cien años de soledad', 'Gabriel García Márquez', 'Novela',
      '9780307474728', 'La saga de la familia Buendía en Macondo.', 1, 1,
    )
  }

  const loanCount = db.prepare('SELECT COUNT(*) AS count FROM loans').get().count

  if (loanCount === 0) {
    const insertLoan = db.prepare(
      `INSERT INTO loans
        (id, book_id, book_title, user_id, loan_date, due_date, return_date, status, renewable)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    )
    insertLoan.run('l1', 'b2', 'Kotlin in Action', 'u1', addDays(-7), addDays(7), null, 'ACTIVE', 1)
    insertLoan.run('l2', 'b1', 'Clean Architecture', 'u1', '2026-03-01', '2026-03-15', '2026-03-12', 'RETURNED', 0)
    insertLoan.run('l3', 'b3', 'El nombre del viento', 'u1', '2026-01-10', '2026-01-24', '2026-01-20', 'RETURNED', 0)
  }

  const reservationCount = db
    .prepare('SELECT COUNT(*) AS count FROM reservations')
    .get().count

  if (reservationCount === 0) {
    const insertReservation = db.prepare(
      `INSERT INTO reservations (id, book_id, book_title, user_id, status, created_at)
       VALUES (?, ?, ?, ?, ?, ?)`,
    )
    insertReservation.run('r1', 'b2', 'Kotlin in Action', 'u1', 'PENDING', addDays(-2))
  }
}

seed()

module.exports = {
  db,
  today,
  addDays,
  newId,
  hashPassword,
  verifyPassword,
}
