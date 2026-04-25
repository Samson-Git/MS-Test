CREATE TABLE products (
    id SERIAL PRIMARY KEY,
    symbol VARCHAR(16) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    ref_price NUMERIC(19,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX idx_product_symbol ON products(symbol);

INSERT INTO products (symbol, name, ref_price) VALUES
    ('AAPL', 'Apple Inc.', 180.00),
    ('MSFT', 'Microsoft Corp.', 420.00),
    ('GOOGL', 'Alphabet Inc.', 155.00),
    ('TSLA', 'Tesla Inc.', 240.00),
    ('AMZN', 'Amazon.com Inc.', 190.00);
