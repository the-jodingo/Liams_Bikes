-- Liam's Bike Rentals: data tier (MySQL 8)
CREATE DATABASE IF NOT EXISTS liams_bikes CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE liams_bikes;

CREATE TABLE IF NOT EXISTS bikes (
  id            INT PRIMARY KEY,
  name          VARCHAR(80)  NOT NULL,
  category      ENUM('ROAD','MOUNTAIN') NOT NULL,
  frame         VARCHAR(40)  NOT NULL,
  gears         INT          NOT NULL,
  price_per_day DECIMAL(8,2) NOT NULL,
  description   VARCHAR(255) NOT NULL,
  image         VARCHAR(120) NOT NULL,
  active        TINYINT(1)   NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS gear (
  id            INT PRIMARY KEY,
  name          VARCHAR(80)  NOT NULL,
  description   VARCHAR(255) NOT NULL,
  price_per_day DECIMAL(8,2) NOT NULL,
  image         VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS bookings (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  bike_id       INT          NOT NULL,
  customer_name VARCHAR(80)  NOT NULL,
  email         VARCHAR(120) NOT NULL,
  start_date    DATE         NOT NULL,
  end_date      DATE         NOT NULL,
  total_price   DECIMAL(10,2) NOT NULL,
  status        VARCHAR(20)  NOT NULL DEFAULT 'CONFIRMED',
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_booking_bike FOREIGN KEY (bike_id) REFERENCES bikes(id),
  INDEX idx_bike_dates (bike_id, start_date, end_date)
);

INSERT INTO bikes (id,name,category,frame,gears,price_per_day,description,image) VALUES
 (1,'Velocita R1','ROAD','Carbon',22,45.00,'Race-ready carbon climber that begs to be ridden fast.','img/road-red.svg'),
 (2,'Aero Sprint','ROAD','Carbon',24,52.00,'Wind-cheating aero frame for flat, fast and furious rides.','img/road-blue.svg'),
 (3,'Gran Fondo Endurance','ROAD','Alloy',20,38.00,'Comfortable geometry for all-day adventures and long weekends.','img/road-teal.svg'),
 (4,'Ridgeback Trail','MOUNTAIN','Alloy',12,40.00,'Confident all-rounder with front suspension for mixed trails.','img/mtb-green.svg'),
 (5,'Summit XC','MOUNTAIN','Carbon',12,55.00,'Lightweight cross-country weapon for punchy climbs.','img/mtb-orange.svg'),
 (6,'Rockhopper Enduro','MOUNTAIN','Alloy',11,48.00,'Long-travel fork and grippy tyres for rowdy descents.','img/mtb-purple.svg')
AS new ON DUPLICATE KEY UPDATE name = new.name;

INSERT INTO gear (id,name,description,price_per_day,image) VALUES
 (1,'Safety Helmet','Ventilated, lightweight and adjustable fit.',6.00,'img/gear-helmet.svg'),
 (2,'Heavy-Duty U-Lock','Hardened steel shackle for peace of mind.',4.00,'img/gear-lock.svg'),
 (3,'LED Light Set','Bright front and rear lights, USB rechargeable.',3.00,'img/gear-lights.svg'),
 (4,'Water Bottle','750 ml bottle with cage. Stay hydrated.',2.00,'img/gear-bottle.svg'),
 (5,'Padded Gloves','Cushioned palms to cut vibration on long rides.',3.00,'img/gear-gloves.svg'),
 (6,'Mini Pump','Compact pump with gauge for roadside fixes.',3.00,'img/gear-pump.svg')
AS new ON DUPLICATE KEY UPDATE name = new.name;

-- Least-privilege application account (change the password!)
CREATE USER IF NOT EXISTS 'liam_app'@'%' IDENTIFIED BY 'ChangeMe-Strong-Password1';
GRANT SELECT, UPDATE ON liams_bikes.bikes TO 'liam_app'@'%';   -- UPDATE is required for SELECT ... FOR UPDATE
GRANT SELECT ON liams_bikes.gear TO 'liam_app'@'%';
GRANT SELECT, INSERT ON liams_bikes.bookings TO 'liam_app'@'%';
FLUSH PRIVILEGES;
