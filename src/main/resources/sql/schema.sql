CREATE DATABASE IF NOT EXISTS travel_system DEFAULT CHARSET utf8mb4;
USE travel_system;

CREATE TABLE IF NOT EXISTS user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE,
  password VARCHAR(200),
  phone VARCHAR(20),
  email VARCHAR(100),
  role ENUM('USER','MERCHANT','ADMIN') DEFAULT 'USER',
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS merchant (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100),
  type ENUM('AIRLINE','HOTEL','SCENIC','CAR'),
  contact VARCHAR(100),
  phone VARCHAR(20),
  status TINYINT DEFAULT 1,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS flight (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  flight_no VARCHAR(20),
  airline VARCHAR(50),
  depart_city VARCHAR(50),
  arrive_city VARCHAR(50),
  depart_time DATETIME,
  arrive_time DATETIME,
  price DECIMAL(10,2),
  merchant_id BIGINT,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS hotel (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  merchant_id BIGINT,
  name VARCHAR(200),
  city VARCHAR(100),
  address VARCHAR(200),
  star INT,
  description TEXT,
  latitude DOUBLE,
  longitude DOUBLE,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS hotel_room (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  hotel_id BIGINT,
  room_type VARCHAR(100),
  price DECIMAL(10,2),
  stock INT,
  breakfast TINYINT,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS scenic (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  merchant_id BIGINT,
  name VARCHAR(200),
  city VARCHAR(100),
  description TEXT,
  open_time VARCHAR(100),
  latitude DOUBLE,
  longitude DOUBLE,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS scenic_ticket (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  scenic_id BIGINT,
  ticket_name VARCHAR(200),
  price DECIMAL(10,2),
  stock INT,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS car_service (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  merchant_id BIGINT,
  car_type VARCHAR(100),
  seats INT,
  price_per_day DECIMAL(10,2),
  description TEXT,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS restaurant (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  merchant_id BIGINT,
  name VARCHAR(200),
  city VARCHAR(100),
  address VARCHAR(200),
  cuisine VARCHAR(100),
  avg_price DECIMAL(10,2),
  description TEXT,
  latitude DOUBLE,
  longitude DOUBLE,
  created_at DATETIME,
  updated_at DATETIME
);
CREATE INDEX idx_restaurant_city ON restaurant(city);

CREATE TABLE IF NOT EXISTS order_main (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  type ENUM('FLIGHT','HOTEL','SCENIC','CAR','RESTAURANT'),
  status ENUM('UNPAID','PAID','CANCELLED','FINISHED') DEFAULT 'UNPAID',
  total_price DECIMAL(10,2),
  detail JSON,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE INDEX idx_flight_search ON flight(depart_city, arrive_city, depart_time);
CREATE INDEX idx_hotel_city ON hotel(city);
CREATE INDEX idx_scenic_city ON scenic(city);
CREATE INDEX idx_order_user ON order_main(user_id, type, status);

ALTER TABLE hotel ADD COLUMN IF NOT EXISTS latitude DOUBLE;
ALTER TABLE hotel ADD COLUMN IF NOT EXISTS longitude DOUBLE;
ALTER TABLE scenic ADD COLUMN IF NOT EXISTS latitude DOUBLE;
ALTER TABLE scenic ADD COLUMN IF NOT EXISTS longitude DOUBLE;

CREATE TABLE IF NOT EXISTS comment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  target_type ENUM('FLIGHT','HOTEL','SCENIC','CAR','RESTAURANT'),
  target_id BIGINT,
  rating INT,
  content TEXT,
  created_at DATETIME,
  updated_at DATETIME
);
CREATE INDEX idx_comment_target ON comment(target_type, target_id);

CREATE TABLE IF NOT EXISTS membership_level (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50),
  min_points INT,
  discount_rate DECIMAL(5,4),
  perks JSON,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS user_membership (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  level_id BIGINT,
  points INT,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS points_tx (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  change_amount INT,
  reason VARCHAR(200),
  order_id BIGINT,
  created_at DATETIME
);

CREATE TABLE IF NOT EXISTS payment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  amount DECIMAL(10,2),
  discount DECIMAL(10,2),
  final_amount DECIMAL(10,2),
  method ENUM('ALIPAY','WECHAT','CARD','BALANCE'),
  status ENUM('PENDING','PAID','CANCELLED') DEFAULT 'PENDING',
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS payment_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  payment_id BIGINT,
  order_id BIGINT
);

CREATE TABLE IF NOT EXISTS payment_plan (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  payment_id BIGINT,
  terms INT,
  status ENUM('ACTIVE','PAID','CANCELLED') DEFAULT 'ACTIVE',
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS payment_plan_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  plan_id BIGINT,
  seq INT,
  due_date DATETIME,
  amount DECIMAL(10,2),
  status ENUM('UNPAID','PAID') DEFAULT 'UNPAID',
  paid_at DATETIME
);

CREATE TABLE IF NOT EXISTS post (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  title VARCHAR(200),
  content TEXT,
  images JSON,
  tags JSON,
  city VARCHAR(100),
  created_at DATETIME,
  updated_at DATETIME
);
CREATE INDEX idx_post_city ON post(city);

CREATE TABLE IF NOT EXISTS favorite (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  target_type VARCHAR(20),
  target_id BIGINT,
  created_at DATETIME
);
CREATE UNIQUE INDEX uniq_fav ON favorite(user_id, target_type, target_id);

CREATE TABLE IF NOT EXISTS cart_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  target_type VARCHAR(20),
  target_id BIGINT,
  quantity INT,
  payload JSON,
  created_at DATETIME,
  updated_at DATETIME
);
CREATE INDEX idx_cart_user ON cart_item(user_id);
