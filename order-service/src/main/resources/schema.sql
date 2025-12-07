-- Добавляем новые колонки в таблицу orders
-- continue-on-error: true в application.yml позволит игнорировать ошибки, если колонки уже существуют

-- Добавляем колонку status_updated_at (игнорируем ошибку, если уже существует)
ALTER TABLE orders ADD COLUMN status_updated_at TIMESTAMP;

-- Обновляем существующие записи
UPDATE orders SET status_updated_at = created_at WHERE status_updated_at IS NULL;

-- Добавляем колонку auto_update_disabled (игнорируем ошибку, если уже существует)
ALTER TABLE orders ADD COLUMN auto_update_disabled BOOLEAN DEFAULT FALSE NOT NULL;

