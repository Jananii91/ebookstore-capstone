-- Seed Categories
INSERT INTO categories (id, name, description) VALUES 
(1, 'Fiction', 'Novels, stories, and imaginative literature') ON CONFLICT (id) DO NOTHING;
INSERT INTO categories (id, name, description) VALUES 
(2, 'Technology & Programming', 'Software engineering, programming languages, and tech advancements') ON CONFLICT (id) DO NOTHING;
INSERT INTO categories (id, name, description) VALUES 
(3, 'Science', 'Physics, biology, space, and general scientific knowledge') ON CONFLICT (id) DO NOTHING;
INSERT INTO categories (id, name, description) VALUES 
(4, 'History', 'World history, historical accounts, and biographies') ON CONFLICT (id) DO NOTHING;
INSERT INTO categories (id, name, description) VALUES 
(5, 'Self-Help & Finance', 'Personal development, investment, and productivity guides') ON CONFLICT (id) DO NOTHING;

-- Reset identity sequence for categories
SELECT setval(pg_get_serial_sequence('categories', 'id'), COALESCE(MAX(id), 1)) FROM categories;

-- Seed Books (Products)
-- Fiction
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(1, 'The Great Gatsby', 'F. Scott Fitzgerald', 'Scribner', 14.99, 25, 'https://images.unsplash.com/photo-1543002588-bfa74002ed7e?auto=format&fit=crop&w=400&q=80', 1, 2) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(2, 'To Kill a Mockingbird', 'Harper Lee', 'J.B. Lippincott & Co.', 12.49, 18, 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=400&q=80', 1, 3) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(3, '1984', 'George Orwell', 'Secker & Warburg', 9.99, 30, 'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=400&q=80', 1, 2) ON CONFLICT (id) DO NOTHING;

-- Technology & Programming
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(4, 'Clean Code', 'Robert C. Martin', 'Prentice Hall', 42.99, 15, 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&w=400&q=80', 2, 4) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(5, 'Effective Java', 'Joshua Bloch', 'Addison-Wesley', 49.99, 12, 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?auto=format&fit=crop&w=400&q=80', 2, 3) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(6, 'Designing Data-Intensive Applications', 'Martin Kleppmann', 'O''Reilly Media', 54.50, 20, 'https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&w=400&q=80', 2, 5) ON CONFLICT (id) DO NOTHING;

-- Science
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(7, 'A Brief History of Time', 'Stephen Hawking', 'Bantam Books', 16.99, 14, 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&w=400&q=80', 3, 3) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(8, 'Cosmos', 'Carl Sagan', 'Random House', 18.00, 10, 'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=400&q=80', 3, 2) ON CONFLICT (id) DO NOTHING;

-- History
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(9, 'Sapiens: A Brief History of Humankind', 'Yuval Noah Harari', 'Harper', 22.99, 40, 'https://images.unsplash.com/photo-1461360370896-922624d12aa1?auto=format&fit=crop&w=400&q=80', 4, 3) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(10, 'The Guns of August', 'Barbara W. Tuchman', 'Macmillan', 15.50, 8, 'https://images.unsplash.com/photo-1447069387593-a5de0862481e?auto=format&fit=crop&w=400&q=80', 4, 4) ON CONFLICT (id) DO NOTHING;

-- Self-Help & Finance
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(11, 'Atomic Habits', 'James Clear', 'Avery', 21.00, 50, 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?auto=format&fit=crop&w=400&q=80', 5, 2) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, author, publisher, price, stock_quantity, cover_image_url, category_id, tentative_delivery_days) VALUES 
(12, 'The Intelligent Investor', 'Benjamin Graham', 'Harper Business', 24.99, 15, 'https://images.unsplash.com/photo-1592488630043-4680bc463133?auto=format&fit=crop&w=400&q=80', 5, 3) ON CONFLICT (id) DO NOTHING;

-- Reset identity sequence for books
SELECT setval(pg_get_serial_sequence('books', 'id'), COALESCE(MAX(id), 1)) FROM books;

-- Seed initial Users
-- john_doe (password: password123, 250 gift points = $2.50)
INSERT INTO users (id, username, email, password, gift_points, created_at) VALUES 
(1, 'john_doe', 'john.doe@example.com', 'password123', 250, NOW()) ON CONFLICT (id) DO NOTHING;
-- jane_smith (password: admin456, 500 gift points = $5.00)
INSERT INTO users (id, username, email, password, gift_points, created_at) VALUES 
(2, 'jane_smith', 'jane.smith@example.com', 'admin456', 500, NOW()) ON CONFLICT (id) DO NOTHING;

-- Reset identity sequence for users
SELECT setval(pg_get_serial_sequence('users', 'id'), COALESCE(MAX(id), 1)) FROM users;
