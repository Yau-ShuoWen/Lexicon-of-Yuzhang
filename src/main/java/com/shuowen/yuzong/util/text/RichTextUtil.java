package com.shuowen.yuzong.util.text;

import com.shuowen.yuzong.dict.data.domain.Reference.DictCode;
import com.shuowen.yuzong.dict.pinyin.data.PinyinConfig;
import com.shuowen.yuzong.util.tuple.Maybe;
import com.shuowen.yuzong.util.tuple.Twin;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;

public class RichTextUtil
{
    private RichTextUtil()
    {
    }
    private static final Pattern EXAMPLE_BLOCK = Pattern.compile("(?m)^\\{ex}\\r?\\n[\\s\\S]*?^\\{/ex}[ \\t]*(?=\\r?\\n|$)");

    /**
     * @param text      需要处理的字段
     * @param data      国际音标查询类
     * @param developer 开发者模式
     * @param dict      可能有也可能没有的字典代号
     * @param isfromDB  是否是从数据库的来的数据
     */
    public static UString format
    (UString text, final PinyinConfig data, boolean developer, Maybe<DictCode> dict, boolean isfromDB)
    {
        String s = text.toString();

        List<String> examples = new ArrayList<>();
        Matcher exampleMatcher = EXAMPLE_BLOCK.matcher(s);
        StringBuffer protectedText = new StringBuffer();
        while (exampleMatcher.find())
        {
            String placeholder = "\uE000EX" + examples.size() + "\uE001";
            examples.add(exampleMatcher.group());
            exampleMatcher.appendReplacement(protectedText, Matcher.quoteReplacement(placeholder));
        }
        exampleMatcher.appendTail(protectedText);
        s = TextPinyinIPA.format(protectedText.toString(), data, developer, dict, isfromDB);
        s = handleAnnotation(s);
        for (int i = 0; i < examples.size(); i++)
            s = s.replace("\uE000EX" + i + "\uE001", examples.get(i));

        return UString.of(s);
        //TODO
        // 同音字表：特殊处理，关联多个汉字条目
    }

    public static UString easyFormatFromTc(String text, final PinyinConfig data)
    {
        return RichTextUtil.format(ScTcText.get(
                text, data.getDialect(), data.getLanguage()
        ), data, false, Maybe.nothing(), true);
    }

    /**
     * 当需要隐藏注释的时候，把那一部分替换成空字符串
     */
    private static String handleAnnotation(String text)
    {
        if (text.isEmpty()) return "";

        StringBuilder result = new StringBuilder();
        String[] lines = text.split("\n", -1); // 保留空行

        boolean inBlockComment = false;

        for (String line : lines)
        {
            String trimmed = line.trim();

            // 进入多行注释
            if (!inBlockComment && trimmed.startsWith("/*"))
            {
                if (!trimmed.endsWith("*/")) inBlockComment = true;// 整行是注释 → 跳过（不输出）
                continue;
            }

            // 在多行注释中
            if (inBlockComment)
            {
                if (trimmed.endsWith("*/")) inBlockComment = false;// 整行都属于注释 → 跳过
                continue;
            }

            String processed = line.replaceAll("/\\*.*?\\*/", "");// 处理“行内注释”

            // 如果这一行删完是空的 → 说明原本是“只有注释”
            if (processed.trim().isEmpty() && !line.trim().isEmpty()) continue; // 这是“注释产生的空行” → 删除

            result.append(processed).append("\n"); // 正常行 or 原本空行 → 保留
        }

        return result.toString();
    }

    /**
     * 检查是否有无效拼音之类的内容<br>
     * 目前的简化方法就是检测句子中是否有{@code " {b 无效"}
     */
    public static boolean checkWarning(UString text)
    {
        return !text.toString().contains("【无效");
    }

    /**
     *
     */
    public static Twin<String> buildSnippet(
            String content, String query, int limit, Pattern pattern)
    {
        content = content.replace("\n", "");

        String prefix = "";
        String body = content;

        Matcher matcher = pattern.matcher(content);

        if (matcher.find() && matcher.start() == 0)
        {
            prefix = matcher.group();
            body = content.substring(prefix.length());
        }

        String lowerQuery = query.toLowerCase();

        String lowerPrefix = prefix.toLowerCase();
        int prefixIdx = lowerPrefix.indexOf(lowerQuery);

        if (prefixIdx != -1)
        {
            String highlightedPrefix =
                    prefix.substring(0, prefixIdx)
                            + "{b " + prefix.substring(prefixIdx, prefixIdx + query.length()) + "}"
                            + prefix.substring(prefixIdx + query.length());

            String snippet = StringTool.limitLength(body, limit, "……");

            return Twin.of(highlightedPrefix, snippet);
        }
        String lowerBody = body.toLowerCase();
        int idx = lowerBody.indexOf(lowerQuery);

        if (idx == -1)
        {
            return Twin.of(prefix, StringTool.limitLength(body, limit, "……"));
        }

        limit = Math.max(limit, query.length());

        int start = Math.max(0, idx - limit / 2);
        int end = Math.min(body.length(), start + limit);
        start = Math.max(0, end - limit);

        String snippet = body.substring(start, end);

        int rel = idx - start;

        snippet = snippet.substring(0, rel)
                + "{b " + snippet.substring(rel, rel + query.length()) + "}"
                + snippet.substring(rel + query.length());

        if (start > 0) snippet = "…… " + snippet;
        if (end < body.length()) snippet += " ……";

        return Twin.of(prefix, snippet);
    }

    public static UString handleRefTitle(UString text)
    {
        var content = text.toString();

        content = content.replaceAll("\\s?\\{\\+\\S+?}\\s?", " ");// 處理 {+xxx} → 刪除，並處理最多一個空格
        content = content.replaceAll("\\{-(\\S+?)}", "{b $1}"); // 處理 {-xxx} 和 {xxx} → {b xxx}
        content = content.replaceAll("\\{(?!b\\s)(\\S+?)}", "{b $1}");// {xxx}（避免重複處理已經是 {b xxx} 的情況）

        content = content.trim().replaceAll("[ \\t]{2,}", " ");// 去掉多餘空格（可選）
        return UString.of(content);
    }
}
