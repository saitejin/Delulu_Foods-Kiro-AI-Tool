-- ============================================================
--   Delulu Foods — Complete Seed Data
--   Run after first app startup (JPA creates all tables)
-- ============================================================

-- ─── COUPONS ────────────────────────────────────────────────
USE delulu_orders;

DELETE FROM coupons WHERE code IN ('WELCOME50','DELULU20','FREEDEL','MONSOON30');

INSERT INTO coupons (code,description,coupon_type,discount_value,max_discount_amount,
  minimum_order_value,total_usage_limit,per_user_usage_limit,usage_count,
  is_active,valid_from,valid_until,created_at,updated_at)
VALUES
('WELCOME50','Flat ₹50 off on your first order','FLAT',50,NULL,149,10000,1,0,1,NOW(),DATE_ADD(NOW(),INTERVAL 1 YEAR),NOW(),NOW()),
('DELULU20','20% off up to ₹100','PERCENTAGE',20,100,199,NULL,3,0,1,NOW(),DATE_ADD(NOW(),INTERVAL 6 MONTH),NOW(),NOW()),
('FREEDEL','Free delivery on orders above ₹299','FREE_DELIVERY',0,NULL,299,NULL,5,0,1,NOW(),DATE_ADD(NOW(),INTERVAL 3 MONTH),NOW(),NOW()),
('MONSOON30','30% off up to ₹150','PERCENTAGE',30,150,299,5000,2,0,1,NOW(),DATE_ADD(NOW(),INTERVAL 3 MONTH),NOW(),NOW());

SELECT CONCAT('Coupons inserted: ', COUNT(*)) as result FROM coupons;

-- ─── ADMIN ACCOUNT ──────────────────────────────────────────
USE delulu_auth;

DELETE FROM auth_accounts WHERE email='admin@delulufoods.com';

-- Password: Admin@1234 (BCrypt hashed)
INSERT INTO auth_accounts (email,password_hash,role,is_active,is_email_verified,created_at,updated_at)
VALUES('admin@delulufoods.com','$2a$12$LqtQyIN1dEjILRUlsHbiN.IJxXOZ.E5.2lGHCwB6gbJfXnTNS1Vha','ADMIN',1,1,NOW(),NOW());

-- Chef account: chef@delulufoods.com / Chef@1234
DELETE FROM auth_accounts WHERE email='chef@delulufoods.com';
INSERT INTO auth_accounts (email,password_hash,role,is_active,is_email_verified,created_at,updated_at)
VALUES('chef@delulufoods.com','$2a$12$LqtQyIN1dEjILRUlsHbiN.IJxXOZ.E5.2lGHCwB6gbJfXnTNS1Vha','CHEF',1,1,NOW(),NOW());

SELECT CONCAT('Auth accounts: ', COUNT(*)) as result FROM auth_accounts;

-- ─── RESTAURANTS ────────────────────────────────────────────
USE delulu_restaurants;

-- Get chef account ID (will be 2 typically, but use subquery pattern)
SET @chef_id = (SELECT id FROM delulu_auth.auth_accounts WHERE email='chef@delulufoods.com' LIMIT 1);
SELECT CONCAT('Chef ID: ', IFNULL(@chef_id, 'NOT FOUND')) as debug;

-- Only insert if chef exists
INSERT IGNORE INTO restaurants (owner_id,name,description,cuisine_type,address_line,city,state,pincode,
  phone,avg_delivery_time_minutes,minimum_order_value,delivery_fee,rating,total_ratings,
  opens_at,closes_at,status,is_veg_only,created_at,updated_at)
VALUES
(@chef_id,'Biryani Palace','Authentic Hyderabadi biryani since 1990','Biryani, Mughlai',
 '12 Brigade Road','Bangalore','Karnataka','560025','9876543210',35,149,30,4.5,1240,
 '10:00:00','23:00:00','ACTIVE',0,NOW(),NOW()),

(@chef_id,'The Burger Lab','Gourmet burgers crafted with love','Burgers, American, Fast Food',
 '45 MG Road','Bangalore','Karnataka','560001','9876543211',25,99,0,4.3,980,
 '11:00:00','23:30:00','ACTIVE',0,NOW(),NOW()),

(@chef_id,'Pizza Republic','Thin crust & wood-fired pizzas','Pizza, Italian, Pasta',
 '78 Indiranagar','Bangalore','Karnataka','560038','9876543212',30,199,20,4.6,1520,
 '11:00:00','23:00:00','ACTIVE',0,NOW(),NOW()),

(@chef_id,'Green Bowl','100% vegan & healthy food','Salads, Vegan, Healthy',
 '23 Koramangala','Bangalore','Karnataka','560034','9876543213',30,149,30,4.2,560,
 '09:00:00','21:00:00','ACTIVE',1,NOW(),NOW()),

(@chef_id,'Wok Express','Pan-Asian noodles and rice','Chinese, Thai, Asian',
 '56 Whitefield','Bangalore','Karnataka','560066','9876543214',28,129,25,4.4,890,
 '10:00:00','22:00:00','ACTIVE',0,NOW(),NOW()),

(@chef_id,'Tandoor House','North Indian classics','North Indian, Tandoor',
 '89 Jayanagar','Bangalore','Karnataka','560041','9876543215',40,199,30,4.7,2100,
 '12:00:00','23:00:00','ACTIVE',0,NOW(),NOW()),

-- Mumbai
(@chef_id,'Mumbai Dabba','Street food of Mumbai','Street Food, Vada Pav, Mumbai',
 '12 Bandra West','Mumbai','Maharashtra','400050','9876541001',25,99,20,4.4,1800,
 '08:00:00','22:00:00','ACTIVE',0,NOW(),NOW()),

-- Delhi
(@chef_id,'Old Delhi Flavours','Authentic Dilli ka khana','North Indian, Mughlai',
 '34 Connaught Place','Delhi','Delhi','110001','9876541002',35,149,30,4.6,2300,
 '10:00:00','23:00:00','ACTIVE',0,NOW(),NOW());

SELECT CONCAT('Restaurants inserted: ', COUNT(*)) as result FROM restaurants;

-- ─── MENU CATEGORIES ────────────────────────────────────────
-- Biryani Palace (r1)
SET @r1 = (SELECT id FROM restaurants WHERE name='Biryani Palace' LIMIT 1);
SET @r2 = (SELECT id FROM restaurants WHERE name='The Burger Lab' LIMIT 1);
SET @r3 = (SELECT id FROM restaurants WHERE name='Pizza Republic' LIMIT 1);

INSERT IGNORE INTO menu_categories (restaurant_id,name,description,display_order,is_active)
VALUES
(@r1,'Biryani',     'Our signature biryanis',  1,1),
(@r1,'Starters',    'Appetizers & kebabs',      2,1),
(@r1,'Breads',      'Fresh from the tandoor',   3,1),
(@r1,'Beverages',   'Refreshing drinks',        4,1),
(@r2,'Burgers',     'Juicy gourmet burgers',    1,1),
(@r2,'Sides',       'Fries & accompaniments',   2,1),
(@r2,'Shakes',      'Thick milkshakes',         3,1),
(@r3,'Pizzas',      'Classic & specialty pizzas',1,1),
(@r3,'Pasta',       'Italian pasta',            2,1),
(@r3,'Garlic Bread','Freshly baked',            3,1);

SELECT CONCAT('Categories inserted: ', COUNT(*)) as result FROM menu_categories;

-- ─── MENU ITEMS ─────────────────────────────────────────────
SET @cat_biryani  = (SELECT id FROM menu_categories WHERE restaurant_id=@r1 AND name='Biryani' LIMIT 1);
SET @cat_starters = (SELECT id FROM menu_categories WHERE restaurant_id=@r1 AND name='Starters' LIMIT 1);
SET @cat_breads   = (SELECT id FROM menu_categories WHERE restaurant_id=@r1 AND name='Breads' LIMIT 1);
SET @cat_bev      = (SELECT id FROM menu_categories WHERE restaurant_id=@r1 AND name='Beverages' LIMIT 1);
SET @cat_burgers  = (SELECT id FROM menu_categories WHERE restaurant_id=@r2 AND name='Burgers' LIMIT 1);
SET @cat_sides    = (SELECT id FROM menu_categories WHERE restaurant_id=@r2 AND name='Sides' LIMIT 1);
SET @cat_pizza    = (SELECT id FROM menu_categories WHERE restaurant_id=@r3 AND name='Pizzas' LIMIT 1);
SET @cat_pasta    = (SELECT id FROM menu_categories WHERE restaurant_id=@r3 AND name='Pasta' LIMIT 1);

INSERT IGNORE INTO menu_items (category_id,name,description,price,discounted_price,food_type,
  is_available,is_bestseller,calories_kcal,prep_time_minutes,rating,total_ratings,display_order,created_at,updated_at)
VALUES
-- Biryani Palace – Biryani
(@cat_biryani,'Hyderabadi Chicken Biryani','Slow-cooked dum biryani with saffron & caramelised onions',329,279,'NON_VEG',1,1,650,35,4.7,890,1,NOW(),NOW()),
(@cat_biryani,'Mutton Biryani','Tender mutton pieces in fragrant basmati rice',399,NULL,'NON_VEG',1,1,720,40,4.6,560,2,NOW(),NOW()),
(@cat_biryani,'Veg Biryani','Fresh vegetables with aromatic spices',249,199,'VEG',1,0,480,30,4.3,320,3,NOW(),NOW()),
(@cat_biryani,'Egg Biryani','Boiled eggs with spiced rice',269,NULL,'EGG',1,0,520,30,4.4,240,4,NOW(),NOW()),
-- Biryani Palace – Starters
(@cat_starters,'Chicken Tikka','Marinated chicken grilled in tandoor',299,249,'NON_VEG',1,1,380,20,4.8,1120,1,NOW(),NOW()),
(@cat_starters,'Paneer Tikka','Cottage cheese marinated & grilled',249,199,'VEG',1,1,320,18,4.5,780,2,NOW(),NOW()),
(@cat_starters,'Seekh Kebab','Minced meat kebabs off the charcoal grill',279,NULL,'NON_VEG',1,0,340,22,4.6,430,3,NOW(),NOW()),
-- Biryani Palace – Breads
(@cat_breads,'Butter Naan','Soft naan brushed with butter',49,NULL,'VEG',1,0,180,8,4.5,560,1,NOW(),NOW()),
(@cat_breads,'Paratha','Flaky whole wheat flatbread',39,NULL,'VEG',1,0,160,8,4.3,320,2,NOW(),NOW()),
-- Biryani Palace – Beverages
(@cat_bev,'Mango Lassi','Thick yogurt mango drink',99,79,'VEG',1,1,220,5,4.6,680,1,NOW(),NOW()),
(@cat_bev,'Masala Chai','Spiced Indian tea',49,NULL,'VEG',1,0,80,5,4.4,340,2,NOW(),NOW()),
-- Burger Lab
(@cat_burgers,'Classic Smash Burger','Double smashed patty with cheese & pickles',299,249,'NON_VEG',1,1,680,18,4.6,920,1,NOW(),NOW()),
(@cat_burgers,'Crispy Chicken Burger','Buttermilk fried chicken with coleslaw',279,NULL,'NON_VEG',1,1,620,18,4.5,760,2,NOW(),NOW()),
(@cat_burgers,'Veggie Crunch Burger','Crispy veggie patty with sriracha mayo',229,199,'VEG',1,0,480,15,4.2,380,3,NOW(),NOW()),
(@cat_burgers,'BBQ Bacon Stack','Double beef with BBQ sauce & bacon',349,NULL,'NON_VEG',1,0,780,20,4.7,440,4,NOW(),NOW()),
(@cat_sides,'Loaded Fries','Crispy fries with cheese sauce & jalapeños',149,119,'VEG',1,1,520,10,4.5,680,1,NOW(),NOW()),
(@cat_sides,'Onion Rings','Beer-battered onion rings',99,NULL,'VEG',1,0,380,8,4.3,320,2,NOW(),NOW()),
-- Pizza Republic
(@cat_pizza,'Margherita','Classic tomato, mozzarella & basil',299,249,'VEG',1,0,580,25,4.4,920,1,NOW(),NOW()),
(@cat_pizza,'Pepperoni Feast','Loaded with pepperoni & mozzarella',399,349,'NON_VEG',1,1,720,28,4.7,1560,2,NOW(),NOW()),
(@cat_pizza,'BBQ Chicken','Grilled chicken with BBQ sauce & red onion',379,NULL,'NON_VEG',1,1,690,28,4.6,1120,3,NOW(),NOW()),
(@cat_pizza,'Paneer Tikka Pizza','Indian fusion pizza with tikka paneer',359,299,'VEG',1,0,650,28,4.5,780,4,NOW(),NOW()),
(@cat_pasta,'Penne Arrabbiata','Penne in spicy tomato sauce',249,199,'VEG',1,0,520,15,4.3,340,1,NOW(),NOW()),
(@cat_pasta,'Chicken Alfredo','Creamy white sauce pasta with grilled chicken',299,NULL,'NON_VEG',1,1,680,18,4.6,560,2,NOW(),NOW());

SELECT CONCAT('Menu items inserted: ', COUNT(*)) as result FROM menu_items;

-- ─── DONE ────────────────────────────────────────────────────
SELECT '✅ Seed data complete!' as STATUS;
