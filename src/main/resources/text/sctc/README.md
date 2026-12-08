# 简繁单字关系

词典异体字入口在 `dictionary-variants.txt` 中单独记录，原试点为「説 → 說」与「𢧐 → 戰」。单字的简体、繁体、异体分类可以直接编辑 `dictionary-character-rules.tsv`：每行是 `原字<TAB>简体<TAB>繁体<TAB>异体`，多个字用「、」分隔，异体栏可空。例：`为<TAB>为<TAB>為<TAB>爲`。此文件是人工维护的覆盖规则，不由审核清单生成；没有列入的字仍按现有 OpenCC、Unihan、`manual.txt` 字表处理。`manual.txt` 已有 `为<=>為爲` 的基础关联，词典规则只明确其中「為」是主繁体、「爲」是异体。公开搜索只在后端规范化异体字，前端输入和地址栏保留用户原文。修改资源后须重启后端。

## 生僻字单向简化整理

本地 `opencc-ts-characters.txt` 有一批 `# @tofu-risk:` 记录，原格式为「繁体字 → 原字＋罕见简体字」。原注释说明罕见字可能在常用字体中缺字，因此把原字作为默认候选。这是显示兼容策略，不代表两个字都应作为简体转换结果。项目已有显示这些生僻字的办法，转换表因此保留对应关系，但去掉这批记录的原字候选，使繁转简返回对应的罕见简体字。

本次范围为原有 895 条 `@tofu-risk` 记录，加上 `薳 → 䓕`，共 896 条。`㸇 → 𤎺`、`𠼤 → 𫪄` 虽然没有对应的单项简转繁记录，也属于这批标记。`咤／吒`、`秘／祕` 不在范围内；不能仅凭「原字＋另一字」的格式判断为生僻字简繁对应。

每条目标记录前保留 `@tofu-risk` 注释，并新增 `@rare-simplification` 标记，记录原先为显示兼容而保留原字的原因。将来重新导入上游字表时，应按这些标记恢复本项目的转换取舍，不要把标记或对应关系当作无用数据清除。此处只整理有明确标记的生僻字；普通字的一对多及按词义转换规则不变。

- `opencc-st-characters.txt`：OpenCC `STCharacters.txt`，简体到繁体，一对多关系按原方向保留。原始文件 4,028 行。
- `opencc-ts-characters.txt`：OpenCC `TSCharacters.txt`，繁体到简体，按原方向保留。原始文件 5,061 行。
- `opencc-tw-variants.txt`、`opencc-hk-variants.txt`：OpenCC 台湾、香港地区字形异体表，分别保留。
- `unihan-simplifiedvariant.txt`、`unihan-traditionalvariant.txt`：Unicode Unihan 18.0.0 的简繁对应属性。
- `unihan-zvariant.txt`：Unicode 的同形同义异码关系。
- `unihan-semanticvariant.txt`：Unicode 的同义异体关系。保留供查阅，不直接作为逐字简繁转换或模糊匹配依据。
- `unihan-specializedsemanticvariant.txt`：仅在特定语境下相关，供 `contextRelatedMappings()` 单独读取，不参与正则合并。
- `manual.txt`：原 `ScTcRegex` 中的人工补充关系，左右两侧各可含多个字。

OpenCC 原始数据：https://github.com/BYVoid/OpenCC/tree/master/data/dictionary ，许可为 Apache-2.0：https://github.com/BYVoid/OpenCC/blob/master/LICENSE 。更新时应从同一版本获取完整文件，并保留源文件头部。两个 OpenCC 文件的完整性已按原始行号核对。

Unihan 原始数据：https://www.unicode.org/Public/18.0.0/ucd/Unihan.zip ，从其中的 `Unihan_Variants.txt` 按属性拆分。原始压缩包 SHA-256：`4C93EA9C1F636451729A840978F1667A53886AF37BA854FDCCE109721C63D43E`。授权文本见本目录的 `UNICODE-LICENSE.txt`；OpenCC 授权文本见 `OPENCC-LICENSE.txt`。

`ScTcCharacterData.sourceMappings()` 提供分来源、未合并的只读映射；`ScTcCharacterConverter` 负责一个 Unicode 汉字的有方向转换；`ScTcRegex` 只负责把可互换字形展开成正则。构造模糊匹配集合时，同义异体和仅在特定语境下相关的异体不参与合并。资源随程序打包，在类初始化时用 Java 类路径读取，不需要 Spring 或数据库。修改文件后需重新启动进程以重新加载。

`ScTcCharacterConverter.lookup("里")` 将大陆简体、台湾繁体和其他异体分开返回；按单字表得到的台湾繁体候选包含「裡、里、哩」，其中「裏」列为其他异体。`lookup("说")` 返回大陆简体「说」、台湾繁体「說」、其他异体「説」。`lookup("为")` 返回大陆简体「为」、台湾繁体「為」、其他异体「爲」。一对多的字形无法在没有词语语境时只选一个。词语转换仍由其他工具处理。

以 `GonnyuGeneralIME/resources/regions/lancong/dictionaries/chars.tsv` 第一列为核对目标：23,902 行，去重后 20,500 个 Unicode 单字，其中 4,972 个位于基本多文种平面之外。仅按可互换字形关系计算，5,009 个目标字有非自身对应，其余 15,491 个按原字匹配；没有找到的对应不能凭字形猜造。最大连通分量为 6 字。以上统计应在更新字表或目标字库后重新核对。
