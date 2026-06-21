-- 内容管理 - 文章表（如已存在则添加缺失字段）
CREATE TABLE IF NOT EXISTS eb_article (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '文章标题',
    author VARCHAR(50) DEFAULT '' COMMENT '作者',
    synopsis VARCHAR(500) DEFAULT '' COMMENT '文章摘要',
    content LONGTEXT COMMENT '文章正文',
    cover_image VARCHAR(500) DEFAULT '' COMMENT '封面图片URL',
    visit INT DEFAULT 0 COMMENT '访问量',
    status TINYINT DEFAULT 1 COMMENT '状态 1=发布 0=隐藏',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 兼容已有表：添加 cover_image 字段
SET @exist := (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'jsy_db' AND TABLE_NAME = 'eb_article' AND COLUMN_NAME = 'cover_image');
SET @sqlstmt := IF(@exist = 0, 'ALTER TABLE eb_article ADD COLUMN cover_image VARCHAR(500) DEFAULT \'\' COMMENT \'封面图片URL\' AFTER content', 'SELECT \'cover_image column already exists\'');
PREPARE stmt FROM @sqlstmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 系统配置表
CREATE TABLE IF NOT EXISTS eb_system_config (
    id INT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    description VARCHAR(255) DEFAULT '' COMMENT '配置说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 系统配置默认数据
INSERT IGNORE INTO eb_system_config (config_key, config_value, description) VALUES
('siteName', '淘宝宝品质商城', '网站名称'),
('servicePhone', '400-888-0000', '客服电话'),
('seoTitle', '淘宝宝', 'SEO标题'),
('copyright', '©2024 淘宝宝', '版权信息'),
('storageType', 'local', '存储方式'),
('maxUpload', '5', '最大上传(MB)');
