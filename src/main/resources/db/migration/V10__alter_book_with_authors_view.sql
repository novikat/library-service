DROP MATERIALIZED VIEW IF EXISTS book_with_authors;

CREATE MATERIALIZED VIEW IF NOT EXISTS book_with_authors AS
SELECT
    b.id AS book_id,
    b.title,
    b.deleted,
    STRING_AGG(a.first_name || ' ' || a.last_name, ', ' ORDER BY a.last_name, a.first_name) AS authors
FROM book b
JOIN book_author ba ON b.id = ba.book_id
JOIN author a ON ba.author_id = a.id
GROUP BY b.id, b.title, b.deleted;

CREATE UNIQUE INDEX idx_book_with_authors_book_id
ON book_with_authors (book_id);