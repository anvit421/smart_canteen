-- SQLite starter data. Loaded automatically when the app creates a new database.
-- Demo account: admin@canteen.com / admin123
INSERT OR IGNORE INTO users (full_name, email, password_hash, phone, role) VALUES
('Canteen Admin', 'admin@canteen.com', '65536:L0/s23y7xN9zmrZJSeyZVA==:+lmP4REvWPVNu1fAlizLiQ1tSnywvvzruNxeFtkCCKE=', '9999999999', 'ADMIN');

INSERT OR IGNORE INTO categories (category_name) VALUES
('Breakfast'), ('Lunch'), ('Snacks'), ('Beverages');

INSERT INTO food_items
  (food_name, description, price, category_id, availability, stock_quantity, low_stock_threshold) VALUES
('Masala Dosa', 'Crispy dosa with potato masala, chutney and sambar', 45.00,
 (SELECT category_id FROM categories WHERE category_name = 'Breakfast'), 1, 50, 10),
('Idli Vada', '2 idlis and 1 vada with sambar', 40.00,
 (SELECT category_id FROM categories WHERE category_name = 'Breakfast'), 1, 50, 10),
('Poha', 'Flattened rice with peanuts and lemon', 30.00,
 (SELECT category_id FROM categories WHERE category_name = 'Breakfast'), 1, 50, 10),
('Aloo Paratha', 'Stuffed paratha with curd and pickle', 50.00,
 (SELECT category_id FROM categories WHERE category_name = 'Breakfast'), 1, 50, 10),
('Veg Thali', 'Rice, 2 chapati, dal, sabzi, salad', 90.00,
 (SELECT category_id FROM categories WHERE category_name = 'Lunch'), 1, 50, 10),
('Paneer Butter Masala Meal', 'Paneer curry with 2 chapati and rice', 110.00,
 (SELECT category_id FROM categories WHERE category_name = 'Lunch'), 1, 50, 10),
('Veg Biryani', 'Fragrant biryani served with raita', 80.00,
 (SELECT category_id FROM categories WHERE category_name = 'Lunch'), 1, 50, 10),
('Chole Bhature', '2 bhature with spicy chole', 70.00,
 (SELECT category_id FROM categories WHERE category_name = 'Lunch'), 1, 50, 10),
('Veg Burger', 'Crispy veg patty with cheese and sauces', 60.00,
 (SELECT category_id FROM categories WHERE category_name = 'Snacks'), 1, 50, 10),
('French Fries', 'Salted golden fries', 40.00,
 (SELECT category_id FROM categories WHERE category_name = 'Snacks'), 1, 50, 10),
('Samosa (2 pcs)', 'Crispy samosa with chutney', 25.00,
 (SELECT category_id FROM categories WHERE category_name = 'Snacks'), 1, 50, 10),
('Veg Sandwich', 'Grilled sandwich with veggies', 35.00,
 (SELECT category_id FROM categories WHERE category_name = 'Snacks'), 1, 50, 10),
('Cold Coffee', 'Chilled coffee with ice cream', 50.00,
 (SELECT category_id FROM categories WHERE category_name = 'Beverages'), 1, 50, 10),
('Masala Chai', 'Hot Indian tea', 15.00,
 (SELECT category_id FROM categories WHERE category_name = 'Beverages'), 1, 50, 10),
('Fresh Lime Soda', 'Sweet or salted', 25.00,
 (SELECT category_id FROM categories WHERE category_name = 'Beverages'), 1, 50, 10),
('Mango Shake', 'Thick mango milkshake', 55.00,
 (SELECT category_id FROM categories WHERE category_name = 'Beverages'), 0, 0, 10);
