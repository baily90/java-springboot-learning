-- 建表
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    age INT DEFAULT 0,
    email VARCHAR(100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,     -- 逻辑删除标记
    INDEX idx_name (name)
);

-- 常用 SQL
INSERT INTO user(name, age) VALUES('牛马', 30);
SELECT * FROM user WHERE age > 18;
UPDATE user SET age = 31 WHERE id = 1;
DELETE FROM user WHERE id = 1;

-- 事务
START TRANSACTION;
UPDATE account SET balance = balance - 100 WHERE id = 1;
UPDATE account SET balance = balance + 100 WHERE id = 2;
COMMIT;
