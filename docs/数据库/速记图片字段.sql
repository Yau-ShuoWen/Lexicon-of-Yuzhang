-- 在 NC.ysw_shorthand 已建表后手动执行。
ALTER TABLE NC.ysw_shorthand
    ADD COLUMN image_id BIGINT NULL AFTER writing;
