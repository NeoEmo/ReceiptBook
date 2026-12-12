-- Атрибуция форков книг.

ALTER TABLE books ADD COLUMN forked_from_id BIGINT;
ALTER TABLE books ADD COLUMN forked_from_title VARCHAR(255);
ALTER TABLE books ADD COLUMN forked_at TIMESTAMP(6) WITH TIME ZONE;

ALTER TABLE books
    ADD CONSTRAINT fk_books_forked_from FOREIGN KEY (forked_from_id) REFERENCES books (id) ON DELETE SET NULL;

CREATE INDEX idx_books_forked_from ON books (forked_from_id);
