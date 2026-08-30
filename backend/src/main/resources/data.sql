-- 航班管理系统初始数据 (仅在 H2 开发环境自动加载)
-- MySQL 部署时请手动执行或使用 flyway/liquibase

INSERT INTO flights (id, flight_number, departure_time, duration, departure_city, arrival_city, aircraft_model, price, punctuality_rate, airline)
SELECT * FROM (
    SELECT 1,  'CA1234', '2026-08-06 08:30', 150, '北京', '上海',   '波音737-800',  1280.00, 95.5, '中国国际航空'
    UNION ALL SELECT 2,  'MU5678', '2026-08-06 10:00', 180, '上海', '广州',   '空客A320',     980.00,  92.3, '中国东方航空'
    UNION ALL SELECT 3,  'CZ9012', '2026-08-06 13:15', 200, '广州', '成都',   '波音787-9',    1560.00, 88.7, '中国南方航空'
    UNION ALL SELECT 4,  'HU3456', '2026-08-06 15:45', 130, '成都', '北京',   '空客A330-300', 1350.00, 96.1, '海南航空'
    UNION ALL SELECT 5,  'CA7890', '2026-08-06 18:00', 240, '北京', '深圳',   '波音777-300ER',2100.00, 90.8, '中国国际航空'
    UNION ALL SELECT 6,  '3U1122', '2026-08-07 07:00', 160, '成都', '昆明',   '空客A319',     650.00,  94.2, '四川航空'
    UNION ALL SELECT 7,  'ZH3344', '2026-08-07 09:30', 190, '深圳', '三亚',   '波音737-900',  1100.00, 93.6, '深圳航空'
    UNION ALL SELECT 8,  'MF5566', '2026-08-07 12:00', 140, '厦门', '武汉',   '波音737-800',  720.00,  91.4, '厦门航空'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM flights);
