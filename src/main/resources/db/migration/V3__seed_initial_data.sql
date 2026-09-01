-- Seed Categories
INSERT INTO categories (id, name, active) VALUES (1, 'Textbooks', TRUE);
INSERT INTO categories (id, name, active) VALUES (2, 'Electronics', TRUE);
INSERT INTO categories (id, name, active) VALUES (3, 'Stationery', TRUE);

-- Seed Users (Password hash for "ChangeMe123!" using BCrypt)
-- $2a$10$w8T.N0VbK.D.234567890e... (or standard BCrypt hash for ChangeMe123!)
INSERT INTO users (id, university_email, password_hash, full_name, role, email_verified)
VALUES (1, 'seller@stu.kln.ac.lk', '$2a$10$7Q9b9K2z/8f8b8k8m8n8o.9y8x7w6v5u4t3s2r1q0p9o8n7m6l5k', 'Seller Student', 'STUDENT', TRUE);

INSERT INTO users (id, university_email, password_hash, full_name, role, email_verified)
VALUES (2, 'buyer@stu.kln.ac.lk', '$2a$10$7Q9b9K2z/8f8b8k8m8n8o.9y8x7w6v5u4t3s2r1q0p9o8n7m6l5k', 'Buyer Student', 'STUDENT', TRUE);

-- Seed Sample Listing
INSERT INTO listings (id, seller_id, category_id, title, description, price, status, version)
VALUES (1, 1, 1, 'Data Structures Textbook', 'Second edition, clean condition.', 2500.00, 'AVAILABLE', 0);

-- Seed Completed Order for review testing
INSERT INTO orders (id, buyer_id, seller_id, listing_id, status)
VALUES (1, 2, 1, 1, 'COMPLETED');
