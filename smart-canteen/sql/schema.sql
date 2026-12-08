-- SQLite schema. The application creates these tables automatically on first launch.
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
  user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
  full_name     TEXT NOT NULL,
  email         TEXT NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  phone         TEXT,
  role          TEXT NOT NULL DEFAULT 'STUDENT' CHECK (role IN ('STUDENT', 'ADMIN')),
  created_at    TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
);

CREATE TABLE IF NOT EXISTS categories (
  category_id   INTEGER PRIMARY KEY AUTOINCREMENT,
  category_name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS food_items (
  food_id              INTEGER PRIMARY KEY AUTOINCREMENT,
  food_name            TEXT NOT NULL,
  description          TEXT,
  price                NUMERIC NOT NULL CHECK (price > 0),
  category_id          INTEGER NOT NULL,
  availability         INTEGER NOT NULL DEFAULT 1 CHECK (availability IN (0, 1)),
  image_path           TEXT,
  stock_quantity       INTEGER NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
  low_stock_threshold  INTEGER NOT NULL DEFAULT 10 CHECK (low_stock_threshold >= 0),
  FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS orders (
  order_id       INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id        INTEGER NOT NULL,
  order_date     TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
  total_amount   NUMERIC NOT NULL CHECK (total_amount >= 0),
  order_status   TEXT NOT NULL DEFAULT 'PENDING'
                 CHECK (order_status IN ('PENDING', 'ACCEPTED', 'PREPARING', 'READY', 'COMPLETED', 'CANCELLED')),
  payment_method TEXT NOT NULL DEFAULT 'CASH'
                 CHECK (payment_method IN ('CASH', 'UPI_SIMULATED', 'CARD_SIMULATED')),
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS order_items (
  order_item_id INTEGER PRIMARY KEY AUTOINCREMENT,
  order_id      INTEGER NOT NULL,
  food_id       INTEGER NOT NULL,
  quantity      INTEGER NOT NULL CHECK (quantity > 0),
  item_price    NUMERIC NOT NULL,
  subtotal      NUMERIC NOT NULL,
  FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
  FOREIGN KEY (food_id) REFERENCES food_items(food_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS payments (
  payment_id     INTEGER PRIMARY KEY AUTOINCREMENT,
  order_id       INTEGER NOT NULL,
  amount         NUMERIC NOT NULL,
  payment_method TEXT NOT NULL CHECK (payment_method IN ('CASH', 'UPI_SIMULATED', 'CARD_SIMULATED')),
  payment_status TEXT NOT NULL DEFAULT 'PENDING' CHECK (payment_status IN ('PENDING', 'PAID')),
  payment_date   TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
  FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_order_date ON orders(order_date);
CREATE INDEX IF NOT EXISTS idx_order_user ON orders(user_id);
