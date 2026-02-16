-- Add pickup_time column to orders table
ALTER TABLE orders ADD COLUMN IF NOT EXISTS pickup_time TIMESTAMP;
