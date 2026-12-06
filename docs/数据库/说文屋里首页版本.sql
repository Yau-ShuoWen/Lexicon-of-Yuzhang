-- 请在部署首页富文本版本功能前手动执行。旧 NC.kvs 文案在首次保存时由后端自动存为第一条历史。
CREATE TABLE NC.ysw_home_revision (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    sc_content MEDIUMTEXT NOT NULL,
    tc_content MEDIUMTEXT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);
