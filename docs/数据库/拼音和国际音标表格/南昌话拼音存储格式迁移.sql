-- 手动执行。先停用会写入南昌话拼音的后台操作；本脚本不由应用自动运行。
-- 备份表名固定，重复执行会在 CREATE TABLE 处停止，避免覆盖第一次备份。
-- 不改 IPA、拼音表展示文档、历史日志中的原文。

CREATE TABLE NC.lac_hanzi_pinyin_backup_20261214 AS
SELECT id, pinyin, note, updated_at FROM NC.lac_hanzi;
CREATE TABLE NC.lac_word_pinyin_backup_20261214 AS
SELECT id, main_py, note, mean, updated_at FROM NC.lac_word;
CREATE TABLE NC.study_word_card_pinyin_backup_20261214 AS
SELECT id, dialect, pinyin FROM NC.study_word_card WHERE dialect = 'lac';
CREATE TABLE NC.reference_pinyin_backup_20261214 AS
SELECT id, content, text, note, updated_at FROM NC.reference;
CREATE TABLE NC.lac_ipa_segment_note_backup_20261214 AS
SELECT code, note FROM NC.lac_ipa_segment;

DELIMITER $$

CREATE PROCEDURE NC.lac_rewrite_brackets_20261214(
    IN source_text LONGTEXT CHARACTER SET utf8mb4,
    OUT rewritten_text LONGTEXT CHARACTER SET utf8mb4
)
BEGIN
    DECLARE search_from INT DEFAULT 1;
    DECLARE open_at INT;
    DECLARE close_at INT;
    DECLARE token_text LONGTEXT CHARACTER SET utf8mb4;
    DECLARE new_token LONGTEXT CHARACTER SET utf8mb4;

    SET rewritten_text = source_text;
    IF source_text IS NOT NULL THEN
        token_loop: LOOP
            SET open_at = LOCATE('[', rewritten_text, search_from);
            IF open_at = 0 THEN LEAVE token_loop; END IF;
            SET close_at = LOCATE(']', rewritten_text, open_at + 1);
            IF close_at = 0 THEN LEAVE token_loop; END IF;
            SET token_text = SUBSTRING(rewritten_text, open_at + 1, close_at - open_at - 1);

            -- 只处理无前缀的方言拼音标记；跳过 [+汉语]、[*音标]、[-音标]、[/原文] 等。
            IF REGEXP_LIKE(
                CONVERT(token_text USING utf8mb4) COLLATE utf8mb4_bin,
                _utf8mb4'^[a-zıẹọüŋë0-9 ]+$' COLLATE utf8mb4_bin,
                'c'
            ) THEN
                SET new_token = REPLACE(REPLACE(token_text, 'ŋ', 'ng'), 'e', 'ë');
                SET rewritten_text = INSERT(rewritten_text, open_at + 1,
                                            CHAR_LENGTH(token_text), new_token);
                SET search_from = open_at + CHAR_LENGTH(new_token) + 2;
            ELSE
                -- JSON 数组的外层 [ 可能包住真正的 [拼音]，继续查找内部的 [。
                SET search_from = open_at + 1;
            END IF;
        END LOOP;
    END IF;
END$$

CREATE PROCEDURE NC.lac_migrate_pinyin_20261214()
BEGIN
    DECLARE finished BOOL DEFAULT FALSE;
    DECLARE row_id INT;
    DECLARE segment_code VARCHAR(5);
    DECLARE old_doc LONGTEXT;
    DECLARE new_doc LONGTEXT;
    DECLARE final_doc LONGTEXT;
    DECLARE old_note LONGTEXT;
    DECLARE new_note LONGTEXT;
    DECLARE old_mean LONGTEXT;
    DECLARE new_mean LONGTEXT;
    DECLARE old_content LONGTEXT;
    DECLARE new_content LONGTEXT;
    DECLARE old_text LONGTEXT;
    DECLARE new_text LONGTEXT;
    DECLARE old_py VARCHAR(255);
    DECLARE new_py VARCHAR(255);
    DECLARE item_path VARCHAR(64);
    DECLARE item_index INT;

    DECLARE hanzi_rows CURSOR FOR
        SELECT id, CAST(pinyin AS CHAR), CAST(note AS CHAR) FROM NC.lac_hanzi;
    DECLARE word_rows CURSOR FOR
        SELECT id, CAST(main_py AS CHAR), CAST(note AS CHAR), CAST(mean AS CHAR)
        FROM NC.lac_word;
    DECLARE reference_rows CURSOR FOR
        SELECT id, content, CAST(text AS CHAR), CAST(note AS CHAR) FROM NC.reference;
    DECLARE segment_rows CURSOR FOR
        SELECT code, CAST(note AS CHAR) FROM NC.lac_ipa_segment;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET finished = TRUE;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    OPEN hanzi_rows;
    hanzi_loop: LOOP
        FETCH hanzi_rows INTO row_id, old_doc, old_note;
        IF finished THEN LEAVE hanzi_loop; END IF;
        SET new_doc = old_doc;
        SET item_index = 0;
        WHILE item_index < JSON_LENGTH(new_doc) DO
            SET item_path = CONCAT('$[', item_index, '].pinyin');
            IF COALESCE(JSON_TYPE(JSON_EXTRACT(new_doc, item_path)), 'NULL') <> 'STRING' THEN
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'lac_hanzi.pinyin contains a non-string item';
            END IF;
            SET old_py = JSON_UNQUOTE(JSON_EXTRACT(new_doc, item_path));
            SET new_py = REPLACE(REPLACE(old_py, 'ŋ', 'ng'), 'e', 'ë');
            IF BINARY new_py <> BINARY old_py THEN
                SET new_doc = JSON_SET(new_doc, item_path, new_py);
            END IF;
            SET item_index = item_index + 1;
        END WHILE;
        CALL NC.lac_rewrite_brackets_20261214(new_doc, final_doc);
        CALL NC.lac_rewrite_brackets_20261214(old_note, new_note);
        IF NOT (BINARY final_doc <=> BINARY old_doc)
           OR NOT (BINARY new_note <=> BINARY old_note) THEN
            UPDATE NC.lac_hanzi SET pinyin = final_doc, note = new_note WHERE id = row_id;
        END IF;
    END LOOP;
    CLOSE hanzi_rows;
    SET finished = FALSE;

    OPEN word_rows;
    word_loop: LOOP
        FETCH word_rows INTO row_id, old_doc, old_note, old_mean;
        IF finished THEN LEAVE word_loop; END IF;
        SET new_doc = old_doc;
        SET item_index = 0;
        WHILE item_index < JSON_LENGTH(new_doc) DO
            SET item_path = CONCAT('$[', item_index, ']');
            IF COALESCE(JSON_TYPE(JSON_EXTRACT(new_doc, item_path)), 'NULL') <> 'STRING' THEN
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'lac_word.main_py contains a non-string item';
            END IF;
            SET old_py = JSON_UNQUOTE(JSON_EXTRACT(new_doc, item_path));
            SET new_py = REPLACE(REPLACE(old_py, 'ŋ', 'ng'), 'e', 'ë');
            IF BINARY new_py <> BINARY old_py THEN
                SET new_doc = JSON_SET(new_doc, item_path, new_py);
            END IF;
            SET item_index = item_index + 1;
        END WHILE;
        CALL NC.lac_rewrite_brackets_20261214(old_note, new_note);
        CALL NC.lac_rewrite_brackets_20261214(old_mean, new_mean);
        IF NOT (BINARY new_doc <=> BINARY old_doc)
           OR NOT (BINARY new_note <=> BINARY old_note)
           OR NOT (BINARY new_mean <=> BINARY old_mean) THEN
            UPDATE NC.lac_word
            SET main_py = new_doc, note = new_note, mean = new_mean WHERE id = row_id;
        END IF;
    END LOOP;
    CLOSE word_rows;
    SET finished = FALSE;

    UPDATE NC.study_word_card
    SET pinyin = REPLACE(REPLACE(pinyin, 'ŋ', 'ng'), 'e', 'ë')
    WHERE dialect = 'lac' AND (BINARY pinyin LIKE '%ŋ%' OR BINARY pinyin LIKE '%e%');

    OPEN reference_rows;
    reference_loop: LOOP
        FETCH reference_rows INTO row_id, old_content, old_text, old_note;
        IF finished THEN LEAVE reference_loop; END IF;
        CALL NC.lac_rewrite_brackets_20261214(old_content, new_content);
        CALL NC.lac_rewrite_brackets_20261214(old_text, new_text);
        CALL NC.lac_rewrite_brackets_20261214(old_note, new_note);
        IF NOT (BINARY new_content <=> BINARY old_content)
           OR NOT (BINARY new_text <=> BINARY old_text)
           OR NOT (BINARY new_note <=> BINARY old_note) THEN
            UPDATE NC.reference
            SET content = new_content, text = new_text, note = new_note WHERE id = row_id;
        END IF;
    END LOOP;
    CLOSE reference_rows;
    SET finished = FALSE;

    OPEN segment_rows;
    segment_loop: LOOP
        FETCH segment_rows INTO segment_code, old_note;
        IF finished THEN LEAVE segment_loop; END IF;
        CALL NC.lac_rewrite_brackets_20261214(old_note, new_note);
        IF NOT (BINARY new_note <=> BINARY old_note) THEN
            UPDATE NC.lac_ipa_segment SET note = new_note WHERE code = segment_code;
        END IF;
    END LOOP;
    CLOSE segment_rows;

    COMMIT;
END$$

DELIMITER ;

CALL NC.lac_migrate_pinyin_20261214();

-- 两个核心 JSON 字段与词卡字段应返回 0。
SELECT 'lac_hanzi.pinyin' AS source, COUNT(*) AS remaining
FROM NC.lac_hanzi AS h
JOIN JSON_TABLE(h.pinyin, '$[*]'
    COLUMNS(py VARCHAR(255) PATH '$.pinyin')) AS x
WHERE BINARY x.py LIKE '%ŋ%' OR BINARY x.py LIKE '%e%'
UNION ALL
SELECT 'lac_word.main_py', COUNT(*)
FROM NC.lac_word AS w
JOIN JSON_TABLE(w.main_py, '$[*]'
    COLUMNS(py VARCHAR(255) PATH '$')) AS x
WHERE BINARY x.py LIKE '%ŋ%' OR BINARY x.py LIKE '%e%'
UNION ALL
SELECT 'study_word_card.pinyin', COUNT(*) FROM NC.study_word_card
WHERE dialect = 'lac' AND (BINARY pinyin LIKE '%ŋ%' OR BINARY pinyin LIKE '%e%');

-- 五种富文本字段中，旧式无前缀 [拼音] 标记也应返回 0。
SET @old_lac_token_20261214 =
    _utf8mb4'\\[[a-zıẹọüŋë0-9 ]*[eŋ][a-zıẹọüŋë0-9 ]*\\]' COLLATE utf8mb4_bin;
SELECT 'lac_hanzi.pinyin/note' AS source, COUNT(*) AS remaining
FROM NC.lac_hanzi
WHERE REGEXP_LIKE(CONVERT(CONCAT_WS(' ', CAST(pinyin AS CHAR), CAST(note AS CHAR))
                          USING utf8mb4) COLLATE utf8mb4_bin,
                  @old_lac_token_20261214 COLLATE utf8mb4_bin, 'c')
UNION ALL
SELECT 'lac_word.note/mean', COUNT(*) FROM NC.lac_word
WHERE REGEXP_LIKE(CONVERT(CONCAT_WS(' ', CAST(note AS CHAR), CAST(mean AS CHAR))
                          USING utf8mb4) COLLATE utf8mb4_bin,
                  @old_lac_token_20261214 COLLATE utf8mb4_bin, 'c')
UNION ALL
SELECT 'reference.content/text/note', COUNT(*) FROM NC.reference
WHERE REGEXP_LIKE(CONVERT(CONCAT_WS(' ', content, CAST(text AS CHAR), CAST(note AS CHAR))
                          USING utf8mb4) COLLATE utf8mb4_bin,
                  @old_lac_token_20261214 COLLATE utf8mb4_bin, 'c')
UNION ALL
SELECT 'lac_ipa_segment.note', COUNT(*) FROM NC.lac_ipa_segment
WHERE REGEXP_LIKE(CONVERT(CAST(note AS CHAR) USING utf8mb4) COLLATE utf8mb4_bin,
                  @old_lac_token_20261214 COLLATE utf8mb4_bin, 'c');

-- 核对后再删除两个临时过程；备份表请保留到应用验证完成。
-- DROP PROCEDURE NC.lac_migrate_pinyin_20261214;
-- DROP PROCEDURE NC.lac_rewrite_brackets_20261214;

-- 若需立即回退本次数据修改，单独执行以下语句；回退会覆盖备份之后的新编辑。
-- START TRANSACTION;
-- UPDATE NC.lac_hanzi AS h JOIN NC.lac_hanzi_pinyin_backup_20261214 AS b ON b.id = h.id
-- SET h.pinyin = b.pinyin, h.note = b.note, h.updated_at = b.updated_at;
-- UPDATE NC.lac_word AS w JOIN NC.lac_word_pinyin_backup_20261214 AS b ON b.id = w.id
-- SET w.main_py = b.main_py, w.note = b.note, w.mean = b.mean, w.updated_at = b.updated_at;
-- UPDATE NC.study_word_card AS c JOIN NC.study_word_card_pinyin_backup_20261214 AS b ON b.id = c.id
-- SET c.pinyin = b.pinyin;
-- UPDATE NC.reference AS r JOIN NC.reference_pinyin_backup_20261214 AS b ON b.id = r.id
-- SET r.content = b.content, r.text = b.text, r.note = b.note, r.updated_at = b.updated_at;
-- UPDATE NC.lac_ipa_segment AS s JOIN NC.lac_ipa_segment_note_backup_20261214 AS b ON b.code = s.code
-- SET s.note = b.note;
-- COMMIT;
