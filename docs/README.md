# 豫章词后端

使用 Java 17。启动类为 [YuZongApplication](../src/main/java/com/shuowen/yuzong/YuZongApplication.java)。查接口时先核对 Controller 类和方法上的路径，再沿调用查业务处理和数据访问。

| 功能 | 源码入口 |
|---|---|
| 字词查询与拼音编辑 | [dict](../src/main/java/com/shuowen/yuzong/dict/) |
| 方言拼音方案 | [linguistics](../src/main/java/com/shuowen/yuzong/linguistics/) |
| 参考资料TSV处理 | [reference](../src/main/java/com/shuowen/yuzong/reference/) |
| 图片上传与书页图片 | [media](../src/main/java/com/shuowen/yuzong/media/) |
| 关卡、词卡与连续学习 | [study](../src/main/java/com/shuowen/yuzong/study/) |
| 日记、速记与字母表 | [ysw](../src/main/java/com/shuowen/yuzong/ysw/) |
| 用户 | [user](../src/main/java/com/shuowen/yuzong/user/) |
| 配置 | [config](../src/main/java/com/shuowen/yuzong/config/) |
| 公共工具 | [util](../src/main/java/com/shuowen/yuzong/util/) |

## 常用资料

- [表结构与迁移脚本](数据库/README.md)
- [简繁第三轮审核](汉字表格/简繁审核第三轮.html) · [运行字表](../src/main/resources/text/sctc/README.md)
- [词库同步](流程/同步词库.txt) · [日记图片新旧格式](日记图片新旧格式.md)
- [待办](如果嫌轻松想要麻烦一点的话.md) · [想法](金点子还是白日梦？.txt)
- [早期设计、阶段报告和停用代码](归档/README.md)

## 命名

- [代码包结构](命名/代码包结构.md)
- [参考资料名称](命名/参考资料名称.md)
- [拼音表必看](命名/拼音表必看.md)
- [提交记录符号说明](命名/提交记录符号说明.md)
- [方言代号命名](命名/方言代号命名.md)
- [术语表格](命名/术语表格.md)

## 语言学

- [WUH武汉话拼音方案：编码](语言学/WUH武汉话拼音方案：编码.md)
- [南京话拼音方案：编码](语言学/南京话拼音方案：编码.md)
- [南宁话拼音方案：编码](语言学/南宁话拼音方案：编码.md)
- [南昌话拼音方案](语言学/南昌话拼音方案.md)
- [南昌话拼音方案：描述](语言学/南昌话拼音方案：描述.md)
- [太原话拼音方案：编码](语言学/太原话拼音方案：编码.md)
- [成都话拼音方案：编码](语言学/成都话拼音方案：编码.md)
- [新增辞书IPA实施SOP](语言学/新增辞书IPA实施SOP.md)
- [武汉话拼音方案：描述](语言学/武汉话拼音方案：描述.md)
- [济南话拼音方案：编码](语言学/济南话拼音方案：编码.md)
- [表格](语言学/表格.md)
- [键盘归一化参数](语言学/键盘归一化参数.md)

## 文字处理

- [标记语言规范：写法](文字处理/标记语言规范：写法.md)
- [标记语言规范：处理](文字处理/标记语言规范：处理.md)

## 汉字表格

- [第一轮审核修订说明](汉字表格/第一轮审核修订说明.md)
- [第二轮审核修订说明](汉字表格/第二轮审核修订说明.md)
- [简繁异体阶段报告](汉字表格/简繁异体阶段报告.md)
- [简繁非一一对应初筛说明](汉字表格/简繁非一一对应初筛说明.md)
