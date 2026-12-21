-- 请手动执行。
SET NAMES utf8mb4;
START TRANSACTION;
INSERT INTO NC.ysw_alphabet (name, introduce, pinyin_table) VALUES
('pascal-pinyin', '帕斯卡拼音以現行漢語拼音為基礎，每個音節的首字母大寫，以大寫字母辨識音節界線，省略隔音符號。零聲母音節直接使用 i、u、ü 起首，如 Yi、Wu、Yu 分別寫作 I、U、Ü。韻母 iu、ui、un（uen）還原為 iou、uei、uen；ü 在 j、q、x 後亦保留兩點，如 Jü、Qüe、Xüan、Jün。可選擇標記聲調及按詞留空格。例如北京 BeiJing、西安 XiAn、文化 UenHua、研究 IanJiou、語言 ÜIan、唯一 UeiI。', '[{"left":{"name":"聲母","code":"initial"},"right":[[["b","p","m","f"]],[["d","t","n","l"]],[["g","k","h"]],[["j","q","x"]],[["zh","ch","sh","r"]],[["z","c","s"]]]},{"left":{"name":"韻母","code":"last"},"right":[[["a","o","e","ê"]],[["ai","ei","ao","ou"]],[["an","en","ang","eng","er"]],[["i","ia","io","ie","iao","iou"]],[["ian","in","iang","ing"]],[["u","ua","uo","uai","uei"]],[["uan","uen","uang","ong"]],[["ü","üe","üan","ün","iong"]]]},{"left":{"name":"零聲母韻母","code":"zero"},"right":[[["A","O","E","Ê"]],[["Ai","Ei","Ao","Ou"]],[["An","En","Ang","Eng","Er"]],[["I","Ia","Io","Ie","Iao","Iou"]],[["Ian","In","Iang","Ing"]],[["U","Ua","Uo","Uai","Uei"]],[["Uan","Uen","Uang","Ueng"]],[["Ü","Üe","Üan","Ün","Iong"]]]},{"left":{"name":"獨立音節","code":"single"},"right":[[["Zhi","Chi","Shi","Ri"]],[["Zi","Ci","Si"]]]}]');
SET @group_name = '《各地人士寄來漢語拼音文字方案彙編》';
UPDATE NC.ysw_alphabet
SET pinyin_table = JSON_ARRAY_INSERT(pinyin_table, '$[2]',
  JSON_OBJECT('left', @group_name, 'right', JSON_ARRAY()))
WHERE name = 'alphabet-catalog'
  AND JSON_SEARCH(pinyin_table, 'one', @group_name, NULL, '$[*].left') IS NULL;
SET @group_path = (SELECT SUBSTRING_INDEX(JSON_UNQUOTE(JSON_SEARCH(pinyin_table, 'one', @group_name, NULL, '$[*].left')), '.left', 1)
FROM NC.ysw_alphabet WHERE name = 'alphabet-catalog');
UPDATE NC.ysw_alphabet
SET pinyin_table = JSON_ARRAY_APPEND(pinyin_table, CONCAT(@group_path, '.right'),
 JSON_OBJECT('name', '帕斯卡拼音', 'example', 'BeiJing', 'url', 'pascal-pinyin'))
WHERE name = 'alphabet-catalog' AND @group_path IS NOT NULL
AND JSON_SEARCH(pinyin_table, 'one', 'pascal-pinyin', NULL, '$[*].right[*].url') IS NULL;
COMMIT;
