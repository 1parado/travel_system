USE travel_system;

INSERT INTO flight (flight_no, airline, depart_city, arrive_city, depart_time, arrive_time, price, merchant_id, created_at, updated_at)
VALUES
('MU5101','China Eastern','SHA','BJS','2025-05-10 08:30:00','2025-05-10 10:45:00', 680.00, NULL, NOW(), NOW()),
('CA1517','Air China','SHA','BJS','2025-05-10 09:15:00','2025-05-10 11:25:00', 720.00, NULL, NOW(), NOW()),
('HU7603','Hainan Airlines','SHA','BJS','2025-05-10 13:00:00','2025-05-10 15:10:00', 599.00, NULL, NOW(), NOW()),
('MU5103','China Eastern','SHA','BJS','2025-05-10 18:20:00','2025-05-10 20:35:00', 560.00, NULL, NOW(), NOW());

INSERT INTO flight (flight_no, airline, depart_city, arrive_city, depart_time, arrive_time, price, merchant_id, created_at, updated_at)
VALUES
('CZ3201','China Southern','SHA','CAN','2025-05-11 08:00:00','2025-05-11 10:30:00', 780.00, NULL, NOW(), NOW());

-- Today flights (based on NOW())
INSERT INTO flight (flight_no, airline, depart_city, arrive_city, depart_time, arrive_time, price, merchant_id, created_at, updated_at)
VALUES
('DEMO101','Demo Air','SHA','BJS', NOW() + INTERVAL 2 HOUR, NOW() + INTERVAL 4 HOUR, 650.00, (SELECT id FROM merchant WHERE name='Demo Airline Merchant'), NOW(), NOW()),
('DEMO102','Demo Air','SHA','BJS', NOW() + INTERVAL 6 HOUR, NOW() + INTERVAL 8 HOUR, 720.00, (SELECT id FROM merchant WHERE name='Demo Airline Merchant'), NOW(), NOW());

-- Merchants
INSERT INTO merchant (name, type, contact, phone, status, created_at, updated_at)
VALUES
('Demo Airline Merchant','AIRLINE','airline-support@demo.com','021-80000000',1,NOW(),NOW()),
('Demo Hotel Group','HOTEL','hotel-support@demo.com','021-80000001',1,NOW(),NOW()),
('Demo Scenic Org','SCENIC','scenic-support@demo.com','021-80000002',1,NOW(),NOW()),
('Demo Car Provider','CAR','car-support@demo.com','021-80000003',1,NOW(),NOW());

-- Hotels
INSERT INTO hotel (merchant_id, name, city, address, star, description, latitude, longitude, created_at, updated_at)
VALUES
((SELECT id FROM merchant WHERE name='Demo Hotel Group'),'春申花园酒店','Shanghai','浦东新区张江路88号',4,'近地铁与商圈，商务与家庭皆宜',31.206,121.567,NOW(),NOW()),
((SELECT id FROM merchant WHERE name='Demo Hotel Group'),'燕京雅居酒店','Beijing','朝阳区国贸东路66号',5,'CBD核心区，景观房型丰富',39.915,116.482,NOW(),NOW()),
((SELECT id FROM merchant WHERE name='Demo Hotel Group'),'西湖云栖度假酒店','Hangzhou','西湖区龙井路18号',5,'临近西湖，休闲度假首选',30.246,120.136,NOW(),NOW());

-- Hotel Rooms
INSERT INTO hotel_room (hotel_id, room_type, price, stock, breakfast, created_at, updated_at)
VALUES
((SELECT id FROM hotel WHERE name='春申花园酒店'),'标准间', 399.00, 20, 1, NOW(), NOW()),
((SELECT id FROM hotel WHERE name='春申花园酒店'),'大床房', 469.00, 15, 1, NOW(), NOW()),
((SELECT id FROM hotel WHERE name='春申花园酒店'),'家庭房', 629.00, 8, 1, NOW(), NOW()),

((SELECT id FROM hotel WHERE name='燕京雅居酒店'),'行政大床房', 899.00, 10, 1, NOW(), NOW()),
((SELECT id FROM hotel WHERE name='燕京雅居酒店'),'豪华双床房', 799.00, 12, 1, NOW(), NOW()),

((SELECT id FROM hotel WHERE name='西湖云栖度假酒店'),'园景房', 699.00, 12, 1, NOW(), NOW()),
((SELECT id FROM hotel WHERE name='西湖云栖度假酒店'),'湖景房', 999.00, 6, 1, NOW(), NOW());

-- Scenic
INSERT INTO scenic (merchant_id, name, city, description, open_time, latitude, longitude, created_at, updated_at)
VALUES
((SELECT id FROM merchant WHERE name='Demo Scenic Org'),'外滩风景区','Shanghai','百年建筑群与江景步道','06:00-22:00',31.240,121.491,NOW(),NOW()),
((SELECT id FROM merchant WHERE name='Demo Scenic Org'),'故宫博物院','Beijing','世界文化遗产，馆藏丰富','08:30-17:00',39.916,116.397,NOW(),NOW()),
((SELECT id FROM merchant WHERE name='Demo Scenic Org'),'西湖风景名胜区','Hangzhou','湖光山色，十景相映','全天开放',30.240,120.160,NOW(),NOW());

-- Scenic Tickets
INSERT INTO scenic_ticket (scenic_id, ticket_name, price, stock, created_at, updated_at)
VALUES
((SELECT id FROM scenic WHERE name='外滩风景区'),'联票（观光+画舫）', 128.00, 200, NOW(), NOW()),
((SELECT id FROM scenic WHERE name='外滩风景区'),'观光票', 60.00, 500, NOW(), NOW()),

((SELECT id FROM scenic WHERE name='故宫博物院'),'成人票', 60.00, 300, NOW(), NOW()),
((SELECT id FROM scenic WHERE name='故宫博物院'),'学生票', 30.00, 200, NOW(), NOW()),

((SELECT id FROM scenic WHERE name='西湖风景名胜区'),'游船票', 80.00, 150, NOW(), NOW()),
((SELECT id FROM scenic WHERE name='西湖风景名胜区'),'联票（游船+茶园）', 168.00, 120, NOW(), NOW());

-- Car Services
INSERT INTO car_service (merchant_id, car_type, seats, price_per_day, description, created_at, updated_at)
VALUES
((SELECT id FROM merchant WHERE name='Demo Car Provider'),'商务MPV', 7, 599.00, '适合家庭与团队短途出行', NOW(), NOW()),
((SELECT id FROM merchant WHERE name='Demo Car Provider'),'豪华轿车', 5, 899.00, '商务接送与城市周边游', NOW(), NOW()),
((SELECT id FROM merchant WHERE name='Demo Car Provider'),'经济型轿车', 5, 299.00, '城市代步，性价比高', NOW(), NOW());

-- Restaurants
INSERT INTO restaurant (merchant_id, name, city, address, cuisine, avg_price, description, latitude, longitude, created_at, updated_at)
VALUES
((SELECT id FROM merchant WHERE name='Demo Hotel Group'),'云海楼','Shanghai','黄浦区南京东路188号','江浙菜', 120.00, '老牌本帮菜，适合家庭聚餐',31.230,121.491,NOW(),NOW()),
((SELECT id FROM merchant WHERE name='Demo Hotel Group'),'京味斋','Beijing','东城区王府井大街88号','北京菜', 150.00, '地道京味菜肴，招牌烤鸭',39.915,116.404,NOW(),NOW()),
((SELECT id FROM merchant WHERE name='Demo Hotel Group'),'湖畔四季','Hangzhou','西湖区北山街66号','杭帮菜', 180.00, '临湖餐厅，环境优雅',30.243,120.150,NOW(),NOW());

INSERT INTO membership_level (name, min_points, discount_rate, perks, created_at, updated_at) VALUES
('青铜', 0, 0.0000, JSON_OBJECT('desc','基础权益'), NOW(), NOW()),
('白银', 1000, 0.0500, JSON_OBJECT('desc','95折'), NOW(), NOW()),
('黄金', 5000, 0.1000, JSON_OBJECT('desc','9折'), NOW(), NOW());
