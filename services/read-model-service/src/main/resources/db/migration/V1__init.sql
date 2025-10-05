CREATE TABLE IF NOT EXISTS read_auction (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    price_current NUMERIC(19,2) NOT NULL,
    bids_count BIGINT NOT NULL DEFAULT 0,
    ends_in TIMESTAMPTZ,
    top_bidder_id VARCHAR(100),
    status VARCHAR(20) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_read_auction_price ON read_auction (price_current DESC);

