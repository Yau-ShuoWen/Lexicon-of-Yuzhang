-- 请手动执行。向 NC.ysw_alphabet 插入三个新方案，并补充目录卡片。
-- 字母表按 MdrPYSceme 的现行映射生成；“零聲母韻母”只列写法与有声母时不同的项。
-- 资料： https://en.wikipedia.org/wiki/Yale_romanization_of_Mandarin
--       https://zh.wikipedia.org/wiki/法國遠東學院拼音
--       https://zh.wikipedia.org/wiki/德國式拼音
SET NAMES utf8mb4;

START TRANSACTION;

INSERT INTO NC.ysw_alphabet (name, introduce, pinyin_table) VALUES
('han-yale', '耶魯拼音由喬治·甘迺迪於1943年為美軍漢語教學設計，拼法照顧英語使用者的讀音習慣。這裡展示目前轉換程序使用的普通話拼寫。', '[{"left":{"name":"聲母","code":"initial"},"right":[[["b","p","m","f"]],[["d","t","n","l"]],[["g","k","h","j"]],[["ch","s","j","ch"]],[["sh","r","dz","ts"]],[["s"]]]},{"left":{"name":"韻母","code":"last"},"right":[[["a","wo","e","e"]],[["ai","ei","au","ou"]],[["an","en","ang","eng"]],[["er","i","ya","yo"]],[["ye","yau","you","yan"]],[["in","yang","ing","u"]],[["wa","wo","wai","wei"]],[["wan","wun","wang","ung"]],[["yu","ywe","ywan","yun"]],[["yung"]]]},{"left":{"name":"零聲母韻母","code":"zero"},"right":[[["o","yi","yin","ying"]],[["wu","wen","weng"]]]},{"left":{"name":"獨立音節","code":"single"},"right":[[["jr","chr","shr","r"]],[["dz","tsz","sz"]]]}]'),
('han-efeo', '法國遠東學院拼音曾廣泛用於法語圈的漢語著作，後來逐漸由漢語拼音取代。這套拼法保留了一些反映舊讀法的寫法。', '[{"left":{"name":"聲母","code":"initial"},"right":[[["p","p''","m","f"]],[["t","t''","n","l"]],[["k","k''","h","k"]],[["k''","h","tch","tch''"]],[["ch","j","ts","ts''"]],[["s"]]]},{"left":{"name":"韻母","code":"last"},"right":[[["a","o","ö","e"]],[["ai","ei","ao","eou"]],[["an","en","ang","eng"]],[["eul","i","ia","io"]],[["ie","iao","ieou","ien"]],[["in","iang","ing","ou"]],[["oua","ouo","ouai","ouei"]],[["ouan","ouen","ouang","ong"]],[["iu","iue","iuan","iun"]],[["iong"]]]},{"left":{"name":"零聲母韻母","code":"zero"},"right":[[["ngo","ngai","ngao","ngeou"]],[["ngan","ngen","ngang","ngeng"]],[["yi","ya","yo","ye"]],[["yao","yeou","yen","yin"]],[["yang","ying","wou","wa"]],[["wo","wai","wei","wan"]],[["wen","wang","weng","yu"]],[["yue","yuan","yun","yong"]]]},{"left":{"name":"獨立音節","code":"single"},"right":[[["tche","tch''e","che","je"]],[["tseu","ts''eu","sseu"]]]}]'),
('han-german', '德國式拼音又稱烈辛—歐特曼式，依德語拼寫習慣轉寫漢語。烈辛、歐特曼等人在二十世紀初的漢語教學中制定並使用這套方案。', '[{"left":{"name":"聲母","code":"initial"},"right":[[["b","p","m","f"]],[["d","t","n","l"]],[["g","k","h","dj"]],[["tj","hs","dsch","tsch"]],[["sch","j","ds","ts"]],[["s"]]]},{"left":{"name":"韻母","code":"last"},"right":[[["a","o","ö","ä"]],[["ai","e","au","ou"]],[["an","ën","ang","ëng"]],[["örl","i","ia","io"]],[["iä","iau","iu","iän"]],[["in","iang","ing","u"]],[["ua","o","uai","ui"]],[["uan","un","uang","ung"]],[["ü","üä","üan","ün"]],[["iung"]]]},{"left":{"name":"零聲母韻母","code":"zero"},"right":[[["o","ya","yo","yä"]],[["yau","yu","yän","yin"]],[["yang","ying","wu","wa"]],[["wo","wai","we","wan"]],[["wën","wang","wëng","yü"]],[["yüä","yüan","yün","yung"]]]},{"left":{"name":"獨立音節","code":"single"},"right":[[["dschï","tschï","schï","jï"]],[["dsï","tsï","sï"]]]}]');

-- 将三张卡片加入现有“漢語拼音”所在的目录分组，重复执行不会重复追加。
SET @mandarin_catalog_group = (
    SELECT SUBSTRING_INDEX(
        JSON_UNQUOTE(JSON_SEARCH(pinyin_table, 'one', 'pinyin', NULL, '$[*].right[*].url')),
        '.right', 1
    )
    FROM NC.ysw_alphabet
    WHERE name = 'alphabet-catalog'
);

UPDATE NC.ysw_alphabet
SET pinyin_table = JSON_ARRAY_APPEND(
    pinyin_table, CONCAT(@mandarin_catalog_group, '.right'),
    JSON_OBJECT('name', '耶魯拼音', 'example', 'byan', 'url', 'han-yale')
)
WHERE name = 'alphabet-catalog'
  AND @mandarin_catalog_group IS NOT NULL
  AND JSON_SEARCH(pinyin_table, 'one', 'han-yale', NULL, '$[*].right[*].url') IS NULL;

UPDATE NC.ysw_alphabet
SET pinyin_table = JSON_ARRAY_APPEND(
    pinyin_table, CONCAT(@mandarin_catalog_group, '.right'),
    JSON_OBJECT('name', '法國遠東學院拼音', 'example', 'pien', 'url', 'han-efeo')
)
WHERE name = 'alphabet-catalog'
  AND @mandarin_catalog_group IS NOT NULL
  AND JSON_SEARCH(pinyin_table, 'one', 'han-efeo', NULL, '$[*].right[*].url') IS NULL;

UPDATE NC.ysw_alphabet
SET pinyin_table = JSON_ARRAY_APPEND(
    pinyin_table, CONCAT(@mandarin_catalog_group, '.right'),
    JSON_OBJECT('name', '德國式拼音', 'example', 'biän', 'url', 'han-german')
)
WHERE name = 'alphabet-catalog'
  AND @mandarin_catalog_group IS NOT NULL
  AND JSON_SEARCH(pinyin_table, 'one', 'han-german', NULL, '$[*].right[*].url') IS NULL;

COMMIT;

SELECT name, JSON_VALID(pinyin_table) AS table_json_valid,
       JSON_LENGTH(pinyin_table) AS section_count,
       CHAR_LENGTH(introduce) AS intro_length
FROM NC.ysw_alphabet
WHERE name IN ('han-yale', 'han-efeo', 'han-german')
ORDER BY name;

SELECT @mandarin_catalog_group AS catalog_group_path,
       JSON_SEARCH(pinyin_table, 'one', 'han-yale', NULL, '$[*].right[*].url') IS NOT NULL AS yale_visible,
       JSON_SEARCH(pinyin_table, 'one', 'han-efeo', NULL, '$[*].right[*].url') IS NOT NULL AS efeo_visible,
       JSON_SEARCH(pinyin_table, 'one', 'han-german', NULL, '$[*].right[*].url') IS NOT NULL AS german_visible
FROM NC.ysw_alphabet
WHERE name = 'alphabet-catalog';

