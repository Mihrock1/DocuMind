-- Enable PostgreSQL vector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Verify database initialization
SELECT current_database();
