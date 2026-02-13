-- V1: Create orders table
-- Order management for Hansagiri Grocery Shop

CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_email VARCHAR(100),
    customer_phone VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_amount DECIMAL(10, 2) NOT NULL,
    total_items INTEGER NOT NULL,
    notes VARCHAR(500),
    rejection_reason VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP,
    ready_at TIMESTAMP,
    completed_at TIMESTAMP
);

-- Indexes for common queries
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_username ON orders(username);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_order_number ON orders(order_number);
CREATE INDEX idx_orders_created_at ON orders(created_at DESC);
CREATE INDEX idx_orders_user_status ON orders(user_id, status);

-- Add comments
COMMENT ON TABLE orders IS 'Customer orders for the grocery shop';
COMMENT ON COLUMN orders.order_number IS 'Unique human-readable order reference number';
COMMENT ON COLUMN orders.status IS 'Order status: PENDING, PROCESSING, READY_TO_CLAIM, COMPLETED, REJECTED';
COMMENT ON COLUMN orders.total_amount IS 'Total order amount in local currency';
COMMENT ON COLUMN orders.rejection_reason IS 'Reason for order rejection (if applicable)';
