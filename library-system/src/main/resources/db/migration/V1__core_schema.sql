-- Core library schema
-- Managed by Flyway. Do not edit after release.

DROP PROCEDURE IF EXISTS add_index_if_not_exists;
DROP PROCEDURE IF EXISTS add_column_if_not_exists;
DELIMITER $$
CREATE PROCEDURE add_index_if_not_exists(
    IN p_table VARCHAR(64), IN p_index VARCHAR(64), IN p_columns VARCHAR(255)
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.statistics
        WHERE table_schema = DATABASE() AND table_name = p_table AND index_name = p_index
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD INDEX `', p_index, '` ', p_columns);
        PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
    END IF;
END$$
CREATE PROCEDURE add_column_if_not_exists(
    IN p_table VARCHAR(64), IN p_column VARCHAR(64), IN p_definition VARCHAR(500)
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = DATABASE() AND table_name = p_table AND column_name = p_column
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition);
        PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

-- 1. 管理员表
CREATE TABLE IF NOT EXISTS admin (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. 图书管理员表
CREATE TABLE IF NOT EXISTS librarian (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 3. 读者表
CREATE TABLE IF NOT EXISTS reader (
    id INT PRIMARY KEY AUTO_INCREMENT,
    reader_id VARCHAR(20) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    gender TINYINT,
    phone VARCHAR(20),
    email VARCHAR(100),
    department VARCHAR(100),
    max_borrow_count INT DEFAULT 5,
    current_borrow_count INT DEFAULT 0,
    fine_amount DECIMAL(10, 2) DEFAULT 0.00,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 4. 图书表
CREATE TABLE IF NOT EXISTS book (
    id INT PRIMARY KEY AUTO_INCREMENT,
    isbn VARCHAR(20) UNIQUE NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(100),
    publisher VARCHAR(100),
    publish_date DATE,
    category VARCHAR(50),
    location VARCHAR(100),
    total_count INT DEFAULT 0,
    available_count INT DEFAULT 0,
    price DECIMAL(10, 2),
    status INT DEFAULT 1 COMMENT '状态：0-下架 1-正常',
    cover_url VARCHAR(255),
    description TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 5. 座位表
CREATE TABLE IF NOT EXISTS seat (
    id INT PRIMARY KEY AUTO_INCREMENT,
    seat_number VARCHAR(20) UNIQUE NOT NULL,
    area VARCHAR(50),
    status TINYINT DEFAULT 0,
    device_id VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 6. 预约表（图书预约/座位预约）
CREATE TABLE IF NOT EXISTS reservation (
    id INT PRIMARY KEY AUTO_INCREMENT,
    reader_id INT NOT NULL,
    book_id INT,
    seat_id INT,
    reservation_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    status TINYINT DEFAULT 0,
    expiry_date DATETIME,
    FOREIGN KEY (reader_id) REFERENCES reader(id),
    FOREIGN KEY (book_id) REFERENCES book(id),
    FOREIGN KEY (seat_id) REFERENCES seat(id)
);

-- 7. 借阅表
CREATE TABLE IF NOT EXISTS borrowing (
    id INT PRIMARY KEY AUTO_INCREMENT,
    reader_id INT NOT NULL,
    book_id INT NOT NULL,
    borrow_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    due_date DATETIME NOT NULL,
    return_date DATETIME,
    renew_count INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    fine_amount DECIMAL(10, 2) DEFAULT 0.00,
    FOREIGN KEY (reader_id) REFERENCES reader(id),
    FOREIGN KEY (book_id) REFERENCES book(id),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 8. 排班表（座位预约）
CREATE TABLE IF NOT EXISTS scheduling (
    id INT PRIMARY KEY AUTO_INCREMENT,
    seat_id INT NOT NULL,
    reader_id INT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status TINYINT DEFAULT 0,
    FOREIGN KEY (seat_id) REFERENCES seat(id),
    FOREIGN KEY (reader_id) REFERENCES reader(id)
);

-- ========================================
-- 为关键查询字段添加索引
-- ========================================
CALL add_index_if_not_exists('book', 'idx_book_title', '(title)');
CALL add_index_if_not_exists('book', 'idx_book_author', '(author)');
CALL add_index_if_not_exists('book', 'idx_book_category', '(category)');
CALL add_index_if_not_exists('borrowing', 'idx_borrowing_reader_id', '(reader_id)');
CALL add_index_if_not_exists('borrowing', 'idx_borrowing_book_id', '(book_id)');
CALL add_index_if_not_exists('borrowing', 'idx_borrowing_status', '(status)');
CALL add_index_if_not_exists('reservation', 'idx_reservation_reader_id', '(reader_id)');
CALL add_index_if_not_exists('reservation', 'idx_reservation_book_id', '(book_id)');
CALL add_index_if_not_exists('reservation', 'idx_reservation_seat_id', '(seat_id)');
CALL add_index_if_not_exists('reservation', 'idx_reservation_status', '(status)');
CALL add_index_if_not_exists('seat', 'idx_seat_area', '(area)');
