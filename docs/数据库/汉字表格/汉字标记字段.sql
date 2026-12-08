-- 上线汉字编辑的新“标记”功能前，由管理员手动执行。
-- NULL 表示未标记；空字符串表示已标记、尚未填写疑惑点。
ALTER TABLE NC.lac_hanzi
    ADD COLUMN mark TEXT NULL COMMENT '编辑标记的疑惑点；NULL 为未标记' AFTER note;

-- 确认新功能已上线且不再需要旧状态数据后，再单独执行：
-- ALTER TABLE NC.lac_hanzi DROP COLUMN status;
