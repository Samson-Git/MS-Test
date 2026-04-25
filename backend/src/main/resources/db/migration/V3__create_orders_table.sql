CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE orders (
    order_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id VARCHAR(50) NOT NULL,
    symbol VARCHAR(16) NOT NULL,
    side VARCHAR(4) NOT NULL,
    type VARCHAR(6) NOT NULL,
    price NUMERIC(19,2),
    quantity BIGINT NOT NULL CHECK (quantity > 0),
    filled_qty BIGINT NOT NULL DEFAULT 0 CHECK (filled_qty >= 0),
    status VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_orders_symbol CHECK (symbol IN ('AAPL', 'MSFT', 'GOOGL', 'TSLA', 'AMZN')),
    CONSTRAINT chk_orders_side CHECK (side IN ('BUY', 'SELL')),
    CONSTRAINT chk_orders_type CHECK (type IN ('LIMIT', 'MARKET')),
    CONSTRAINT chk_orders_status CHECK (status IN ('OPEN', 'PARTIAL', 'FILLED', 'CANCELLED')),
    CONSTRAINT chk_orders_price_required_for_limit CHECK (
        (type = 'LIMIT' AND price IS NOT NULL AND price >= 0)
        OR type = 'MARKET'
    )
);

CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_symbol ON orders(symbol);
CREATE INDEX idx_orders_status ON orders(status);
