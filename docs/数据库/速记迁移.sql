-- 请先确认旧表 ysw.writing 的字段与提问中的定义一致，再手动执行。
-- 新表增加 id 作为稳定的详情页地址；旧表保持不变。
CREATE TABLE NC.ysw_shorthand (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    writing VARCHAR(1000) NULL,
    tag VARCHAR(500) NULL,
    i INT NULL,
    note VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO NC.ysw_shorthand (title, writing, tag, i, note, created_at, updated_at)
SELECT `main`, pronunciation, tag, i, note, created_at, updated_at
FROM ysw.writing
ORDER BY i IS NULL, i, created_at, `main`;

-- 对比两表行数，确认迁移结果后再使用新页面。
SELECT (SELECT COUNT(*) FROM ysw.writing) AS old_count,
       (SELECT COUNT(*) FROM NC.ysw_shorthand) AS new_count;
