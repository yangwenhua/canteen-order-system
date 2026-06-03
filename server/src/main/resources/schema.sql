CREATE TABLE IF NOT EXISTS users (
  id VARCHAR(64) PRIMARY KEY,
  phone VARCHAR(20) NOT NULL UNIQUE,
  name VARCHAR(80) NOT NULL,
  department VARCHAR(120) NOT NULL,
  role VARCHAR(32) NOT NULL,
  status VARCHAR(32) NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80) NOT NULL UNIQUE,
  creator VARCHAR(80) NOT NULL DEFAULT 'admin',
  display_in_daily TINYINT(1) NOT NULL DEFAULT 1,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS dishes (
  id VARCHAR(64) PRIMARY KEY,
  category VARCHAR(80) NOT NULL,
  name VARCHAR(120) NOT NULL,
  description VARCHAR(500) NOT NULL DEFAULT '',
  image VARCHAR(255) NOT NULL DEFAULT '',
  price DECIMAL(10,2) NOT NULL,
  meal_types VARCHAR(80) NOT NULL DEFAULT 'breakfast,lunch',
  status VARCHAR(32) NOT NULL DEFAULT 'on_sale',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS menu_publications (
  id VARCHAR(64) PRIMARY KEY,
  menu_date DATE NOT NULL,
  meal_type VARCHAR(32) NOT NULL,
  dish_ids TEXT NULL,
  dish_names TEXT NOT NULL,
  stock_json TEXT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'published',
  publisher VARCHAR(80) NOT NULL DEFAULT 'admin',
  published_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NULL,
  UNIQUE KEY uk_menu_publications_date_meal (menu_date, meal_type),
  INDEX idx_menu_publications_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS notices (
  id VARCHAR(64) PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  type VARCHAR(40) NOT NULL DEFAULT '公告',
  content TEXT NULL,
  image VARCHAR(255) NOT NULL DEFAULT '',
  publisher VARCHAR(80) NOT NULL DEFAULT 'admin',
  published_at DATE NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'published',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS orders (
  id VARCHAR(64) PRIMARY KEY,
  user_id VARCHAR(64) NOT NULL,
  meal_type VARCHAR(32) NOT NULL,
  pickup_date DATE NOT NULL,
  pickup_location VARCHAR(120) NOT NULL,
  pickup_code VARCHAR(80) NOT NULL,
  status VARCHAR(32) NOT NULL,
  total_amount DECIMAL(10,2) NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  cancelled_at DATETIME NULL,
  updated_at DATETIME NULL,
  INDEX idx_orders_user_id (user_id),
  INDEX idx_orders_status (status),
  INDEX idx_orders_pickup_date (pickup_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS order_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id VARCHAR(64) NOT NULL,
  dish_id VARCHAR(64) NOT NULL,
  name VARCHAR(120) NOT NULL,
  category VARCHAR(80) NOT NULL,
  image VARCHAR(255) NOT NULL DEFAULT '',
  price DECIMAL(10,2) NOT NULL,
  quantity INT NOT NULL,
  subtotal DECIMAL(10,2) NOT NULL,
  INDEX idx_order_items_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS consumptions (
  id VARCHAR(64) PRIMARY KEY,
  user_id VARCHAR(64) NOT NULL,
  order_id VARCHAR(64) NULL,
  title VARCHAR(120) NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  type VARCHAR(32) NOT NULL DEFAULT 'order',
  status VARCHAR(32) NOT NULL DEFAULT 'success',
  occurred_at DATETIME NOT NULL,
  INDEX idx_consumptions_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS messages (
  id VARCHAR(64) PRIMARY KEY,
  user_id VARCHAR(64) NOT NULL,
  title VARCHAR(120) NOT NULL,
  content TEXT NOT NULL,
  `read` TINYINT(1) NOT NULL DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_messages_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS feedback (
  id VARCHAR(64) PRIMARY KEY,
  user_id VARCHAR(64) NOT NULL,
  content TEXT NOT NULL,
  contact VARCHAR(120) NOT NULL DEFAULT '',
  status VARCHAR(32) NOT NULL DEFAULT 'pending',
  reply TEXT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS surveys (
  id VARCHAR(64) PRIMARY KEY,
  user_id VARCHAR(64) NOT NULL,
  answers_json TEXT NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'submitted',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS survey_questions (
  id VARCHAR(64) PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  type VARCHAR(32) NOT NULL DEFAULT 'radio',
  options_json TEXT NOT NULL,
  required_flag TINYINT(1) NOT NULL DEFAULT 1,
  sort_order INT NOT NULL DEFAULT 0,
  status VARCHAR(32) NOT NULL DEFAULT 'enabled',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NULL,
  INDEX idx_survey_questions_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS operation_logs (
  id VARCHAR(64) PRIMARY KEY,
  action VARCHAR(80) NOT NULL,
  target VARCHAR(120) NOT NULL,
  detail TEXT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS external_push_logs (
  id VARCHAR(64) PRIMARY KEY,
  target VARCHAR(80) NOT NULL,
  payload TEXT NULL,
  skipped TINYINT(1) NOT NULL DEFAULT 1,
  reason VARCHAR(120) NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO users (id, phone, name, department, role, status) VALUES
('user-1', '13800000000', '内部员工', '员工食堂', 'employee', 'active'),
('admin-1', '13900000000', '后台管理员', '员工食堂', 'admin', 'active');

INSERT IGNORE INTO categories (id, name, sort_order) VALUES
(1, '精选套餐', 1),
(2, '热销产品', 2),
(3, '新品上线', 3),
(4, '家常炒菜', 4),
(5, '甜品点心', 5),
(6, '蔬菜汤汁', 6),
(7, '酒水饮品', 7);

INSERT IGNORE INTO dishes (id, category, name, description, image, price, meal_types, status) VALUES
('dish-1', '精选套餐', '荤素搭配套餐', '蒜香小龙虾是以鲜活小龙虾为主料，荤素搭配营养均衡', '/assets/order/dish-package.png', 32.00, 'breakfast,lunch', 'on_sale'),
('dish-2', '精选套餐', '牛腱子卤肉', '卤香浓郁，搭配时蔬和米饭', '/assets/order/dish-beef.png', 24.00, 'breakfast,lunch', 'on_sale'),
('dish-3', '热销产品', '肉丝面', '热汤面食，适合早餐预订', '/assets/order/dish-secondary.png', 12.00, 'breakfast', 'on_sale'),
('dish-4', '新品上线', '大肉包', '松软面皮，肉馅鲜香，适合早餐搭配', '/assets/order/dish-package.png', 6.00, 'breakfast', 'on_sale'),
('dish-5', '家常炒菜', '家常小炒', '时令蔬菜搭配肉片，口味家常', '/assets/order/dish-beef.png', 18.00, 'lunch', 'on_sale'),
('dish-6', '甜品点心', '南瓜粥', '香甜软糯，营养暖胃', '/assets/order/dish-secondary.png', 8.00, 'breakfast', 'on_sale'),
('dish-7', '蔬菜汤汁', '蔬菜汤', '清爽汤汁，搭配套餐更均衡', '/assets/order/dish-package.png', 5.00, 'lunch', 'on_sale'),
('dish-8', '酒水饮品', '鲜榨豆浆', '现磨豆香，冷热可选', '/assets/order/dish-secondary.png', 4.00, 'breakfast,lunch', 'on_sale');

INSERT IGNORE INTO notices (id, title, type, content, image, publisher, published_at, status) VALUES
('notice-1', '食堂上新公告公示公告公示公告公示', '公告', '2026年1月19日-1月25日菜单已发布。', '/assets/home/notice-1.png', 'admin', '2026-01-21', 'published'),
('notice-2', '食堂上新公告公示', '公告', '食堂新品已上线。', '/assets/home/notice-2.png', 'admin', '2026-01-21', 'published'),
('notice-3', '食堂上新公告公示', '公告', '请按时到指定取餐柜取餐。', '/assets/home/notice-3.png', 'admin', '2026-01-21', 'published');

INSERT IGNORE INTO messages (id, user_id, title, content, `read`, created_at) VALUES
('message-1', 'user-1', '菜单发布', '2026年1月19日-1月25日菜单已发布。', 1, '2026-01-21 00:00:00');

INSERT IGNORE INTO menu_publications (id, menu_date, meal_type, dish_names, status, publisher, published_at) VALUES
('menu-20260121-breakfast', '2026-01-21', 'breakfast', '肉丝面,大肉包,油条,南瓜粥,肠粉,胡辣汤', 'published', 'admin', '2026-01-21 06:55:00'),
('menu-20260121-lunch', '2026-01-21', 'lunch', '荤素搭配套餐,牛腱子卤肉,家常炒菜,蔬菜汤汁', 'published', 'admin', '2026-01-21 06:55:00');

INSERT IGNORE INTO survey_questions (id, title, type, options_json, required_flag, sort_order, status) VALUES
('question-1', '您对今日菜品口味是否满意？', 'radio', '["满意","一般","不满意"]', 1, 1, 'enabled'),
('question-2', '您对取餐速度是否满意？', 'radio', '["满意","一般","不满意"]', 1, 2, 'enabled'),
('question-3', '您对食堂卫生是否满意？', 'radio', '["满意","一般","不满意"]', 1, 3, 'enabled'),
('question-4', '其他建议', 'textarea', '[]', 0, 4, 'enabled');
