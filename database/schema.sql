-- =============================================
-- 单词记忆本 数据库建表脚本
-- 数据库: MySQL 8.0+
-- =============================================

CREATE DATABASE IF NOT EXISTS word_memorizer
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE word_memorizer;

-- -----------------------------------------
-- 单词表 (words)
-- 存储所有单词及其学习状态
-- -----------------------------------------
CREATE TABLE IF NOT EXISTS words (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    english         VARCHAR(200)    NOT NULL COMMENT '英文单词',
    chinese         VARCHAR(500)    NOT NULL COMMENT '中文释义',
    phonetic        VARCHAR(200)    DEFAULT '' COMMENT '音标',
    example         VARCHAR(1000)   DEFAULT '' COMMENT '例句',
    example_translation VARCHAR(500) DEFAULT '' COMMENT '例句翻译',
    category        VARCHAR(50)     DEFAULT '自定义' COMMENT '单词分类',
    review_stage    INT             DEFAULT 0 COMMENT '复习阶段(0-5)',
    next_review_time BIGINT         NOT NULL COMMENT '下次复习时间戳',
    created_at      BIGINT          NOT NULL COMMENT '创建时间戳',
    review_count    INT             DEFAULT 0 COMMENT '总复习次数',
    correct_count   INT             DEFAULT 0 COMMENT '正确次数',
    is_mastered     TINYINT(1)      DEFAULT 0 COMMENT '是否已掌握',
    INDEX idx_category (category),
    INDEX idx_next_review (next_review_time),
    INDEX idx_english (english),
    INDEX idx_is_mastered (is_mastered)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='单词表';

-- -----------------------------------------
-- 复习记录表 (review_records)
-- 记录每次复习的详细信息
-- -----------------------------------------
CREATE TABLE IF NOT EXISTS review_records (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    word_id         BIGINT          NOT NULL COMMENT '关联单词ID',
    english         VARCHAR(200)    DEFAULT '' COMMENT '单词（冗余）',
    review_time     BIGINT          NOT NULL COMMENT '复习时间戳',
    is_correct      TINYINT(1)      NOT NULL COMMENT '是否正确',
    stage           INT             DEFAULT 0 COMMENT '复习阶段',
    duration_seconds INT            DEFAULT 0 COMMENT '耗时(秒)',
    INDEX idx_word_id (word_id),
    INDEX idx_review_time (review_time),
    FOREIGN KEY (word_id) REFERENCES words(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='复习记录表';

-- -----------------------------------------
-- 插入示例数据
-- -----------------------------------------
INSERT INTO words (english, chinese, phonetic, example, example_translation, category, review_stage, next_review_time, created_at)
VALUES
('abandon',   '放弃；遗弃',    '/əˈbændən/',      'They had to abandon the plan.', '他们不得不放弃这个计划。',  'CET-4', 0, UNIX_TIMESTAMP()*1000, UNIX_TIMESTAMP()*1000),
('brilliant', '杰出的；明亮的', '/ˈbrɪliənt/',     'She has a brilliant mind.',    '她有一个聪明的头脑。',      'CET-4', 0, UNIX_TIMESTAMP()*1000, UNIX_TIMESTAMP()*1000),
('comprehensive', '全面的；综合的', '/ˌkɒmprɪˈhensɪv/', 'a comprehensive review', '对局势的全面审查', 'CET-6', 0, UNIX_TIMESTAMP()*1000, UNIX_TIMESTAMP()*1000),
('diverse',   '不同的；多样的',  '/daɪˈvɜːrs/',    'a diverse range of products',  '多种多样的产品',            'CET-4', 0, UNIX_TIMESTAMP()*1000, UNIX_TIMESTAMP()*1000),
('elaborate', '精心制作的；详尽的', '/ɪˈlæbərət/','an elaborate design',           '精心的设计',                'CET-6', 0, UNIX_TIMESTAMP()*1000, UNIX_TIMESTAMP()*1000);
