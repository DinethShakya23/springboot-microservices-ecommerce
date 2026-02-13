-- V2: Create order_items table
-- Order items linked to orders

CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    product_code VARCHAR(50),
    unit_price DECIMAL(10, 2) NOT NULL,
    quantity INTEGER NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    image_url VARCHAR(500),
    unit VARCHAR(20)
);

-- Indexes
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_items_product_id ON order_items(product_id);

-- Add comments
COMMENT ON TABLE order_items IS 'Individual items within an order';
COMMENT ON COLUMN order_items.product_id IS 'Reference to product in catalog service';
COMMENT ON COLUMN order_items.unit_price IS 'Price per unit at time of order';
COMMENT ON COLUMN order_items.subtotal IS 'unit_price * quantity';
COMMENT ON COLUMN order_items.unit IS 'Unit of measure (kg, piece, liter, etc.)';
