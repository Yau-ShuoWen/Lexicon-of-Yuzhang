package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import java.util.List;
import org.springframework.stereotype.Component;

import com.hankcs.hanlp.HanLP;
import com.shuowen.yuzong.linguistics.Mandarin.HanLPinyinTool;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin;
import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.text.ScTcText;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** 国家通用盲文，依据 GF 0019-2018 的声韵母及标调规则。 */
@Component
public final class NationalBraille implements Converter
{
    record Request(String text, boolean tone, boolean omitTone, boolean segment)
    {
        Request
        {
            Converter.requireText(text);
        }
    }

    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.NationalBraille, "format", "漢語文本→轉寫", Request.class, List.of(
                new Option("tone", "標記聲調", true, null),
                new Option("omitTone", "聲調省寫", true, "tone"),
                new Option("segment", "分詞", true, null)),
                (input, language) -> format(input.text(), input.tone(), input.tone() && input.omitTone(), input.segment()));
    }

    private static final Map<String, String> INITIALS = Map.ofEntries(
            Map.entry("b", "⠃"),
            Map.entry("p", "⠏"),
            Map.entry("m", "⠍"),
            Map.entry("f", "⠋"),
            Map.entry("d", "⠙"),
            Map.entry("t", "⠞"),
            Map.entry("n", "⠝"),
            Map.entry("l", "⠇"),
            Map.entry("g", "⠛"),
            Map.entry("j", "⠛"),
            Map.entry("k", "⠅"),
            Map.entry("q", "⠅"),
            Map.entry("h", "⠓"),
            Map.entry("x", "⠓"),
            Map.entry("zh", "⠌"),
            Map.entry("ch", "⠟"),
            Map.entry("sh", "⠱"),
            Map.entry("r", "⠚"),
            Map.entry("z", "⠵"),
            Map.entry("c", "⠉"),
            Map.entry("s", "⠎"));
    private static final Map<String, String> FINALS = Map.ofEntries(
            Map.entry("er", "⠗"),
            Map.entry("a", "⠔"),
            Map.entry("e", "⠢"),
            Map.entry("o", "⠢"),
            Map.entry("ai", "⠪"),
            Map.entry("ei", "⠮"),
            Map.entry("ao", "⠖"),
            Map.entry("ou", "⠷"),
            Map.entry("an", "⠧"),
            Map.entry("en", "⠴"),
            Map.entry("ang", "⠦"),
            Map.entry("eng", "⠼"),
            Map.entry("i", "⠊"),
            Map.entry("ia", "⠫"),
            Map.entry("ie", "⠑"),
            Map.entry("iao", "⠜"),
            Map.entry("iou", "⠳"),
            Map.entry("ian", "⠩"),
            Map.entry("in", "⠣"),
            Map.entry("iang", "⠭"),
            Map.entry("ing", "⠡"),
            Map.entry("u", "⠥"),
            Map.entry("ua", "⠿"),
            Map.entry("uo", "⠕"),
            Map.entry("uai", "⠽"),
            Map.entry("uei", "⠺"),
            Map.entry("uan", "⠻"),
            Map.entry("uen", "⠒"),
            Map.entry("uang", "⠶"),
            Map.entry("ong", "⠲"),
            Map.entry("ueng", "⠲"),
            Map.entry("ü", "⠬"),
            Map.entry("üe", "⠾"),
            Map.entry("üan", "⠯"),
            Map.entry("ün", "⠸"),
            Map.entry("iong", "⠹"),
            Map.entry("iê", "⠑"),
            Map.entry("ien", "⠣"),
            Map.entry("ieng", "⠡"),
            Map.entry("üen", "⠸"),
            Map.entry("üê", "⠾"),
            Map.entry("üeng", "⠹"),
            Map.entry("ê", "⠢"));
    private static final char NUMBER_SIGN = '⠼';
    private static final String DIGIT_CELLS = "⠚⠁⠃⠉⠙⠑⠋⠛⠓⠊";
    private static final char LOWERCASE_SIGN = '⠰';
    private static final char UPPERCASE_SIGN = '⠠';
    private static final String LETTER_CELLS = "⠁⠃⠉⠙⠑⠋⠛⠓⠊⠚⠅⠇⠍⠝⠕⠏⠟⠗⠎⠞⠥⠧⠺⠭⠽⠵";
    private static final String[] TONES = {"", "⠁", "⠂", "⠄", "⠆"};
    private static final Set<String> SECOND_OMISSION = Set.of("p", "m", "t", "n", "h", "q", "ch", "r", "c");
    private static final Set<String> FOURTH_EXCEPTIONS = Set.of("le", "zi", "yi", "er", "wo", "ye", "you", "e");
    private static final Map<String, String> PUNCTUATION = Map.ofEntries(
            Map.entry("，", "⠐"),
            Map.entry("；", "⠰"),
            Map.entry("：", "⠤"),
            Map.entry("、", "⠈"),
            Map.entry("-", "⠤"),
            Map.entry("。", "⠐⠆"),
            Map.entry("！", "⠰⠂"),
            Map.entry("？", "⠐⠄"),
            Map.entry("·", "⠠⠄"),
            Map.entry("——", "⠠⠤"),
            Map.entry("“", "⠘"),
            Map.entry("”", "⠘"),
            Map.entry("‘", "⠘⠘"),
            Map.entry("’", "⠘⠘"),
            Map.entry("（", "⠰⠄"),
            Map.entry("）", "⠠⠆"),
            Map.entry("［", "⠰⠆"),
            Map.entry("］", "⠰⠆"),
            Map.entry("……", "⠐⠐⠐"),
            Map.entry("《", "⠐⠤"),
            Map.entry("》", "⠤⠂"),
            Map.entry("〈", "⠐⠄"),
            Map.entry("〉", "⠠⠂"),
            Map.entry("•", "⠠⠄"),
            Map.entry("*", "⠶⠔"),
            Map.entry("—", "⠠⠤"),
            Map.entry("…", "⠐⠐⠐"),
            Map.entry(",", "⠐"),
            Map.entry(";", "⠰"),
            Map.entry(":", "⠤"),
            Map.entry(".", "⠐⠆"),
            Map.entry("!", "⠰⠂"),
            Map.entry("?", "⠐⠄"),
            Map.entry("(", "⠰⠄"),
            Map.entry(")", "⠠⠆"),
            Map.entry("[", "⠰⠆"),
            Map.entry("]", "⠰⠆"));

    public static String format(HanPinyin pinyin, boolean tone, boolean omitTone)
    {
        String initial = pinyin.getShengmu().name();
        if (initial.equals("$")) initial = "";
        String medial = pinyin.getJiemu().name().replace("$", "");
        String finalPart = pinyin.getYunmu().name().replace("$", "");
        String rhyme = medial + finalPart;
        String result = INITIALS.getOrDefault(initial, "") + FINALS.getOrDefault(rhyme, "");
        if (result.isEmpty() || (!rhyme.isEmpty() && !FINALS.containsKey(rhyme)))
            return pinyin.getSyll();
        int value = pinyin.getTone();
        if (!tone || value == 0) return result;
        if (omitTone && shouldOmit(initial, pinyin.getSyll(), value)) return result;
        return result + TONES[value];
    }

    private static boolean shouldOmit(String initial, String syllable, int tone)
    {
        if (initial.isEmpty())
        {
            if (syllable.equals("o")) return true;
            if (syllable.equals("yi")) return tone == 1;
            if (syllable.equals("er")) return tone == 2;
            if (syllable.equals("wo") || syllable.equals("ye") || syllable.equals("you")) return tone == 3;
            if (syllable.equals("e")) return false;
        }
        return switch (tone)
        {
            case 1 -> initial.equals("f");
            case 2 -> SECOND_OMISSION.contains(initial) && !syllable.equals("tou");
            case 4 -> !initial.equals("f") && !SECOND_OMISSION.contains(initial)
                    && !FOURTH_EXCEPTIONS.contains(syllable);
            default -> false;
        };
    }

    public static String format(String input, boolean tone, boolean omitTone, boolean segment)
    {
        String text = ScTcText.get(input, Language.SC).toString();
        var readings = HanLPinyinTool.textPinyin(text);
        Set<Integer> boundaries = new HashSet<>();
        if (segment)
        {
            int offset = 0;
            for (var term : HanLP.segment(text))
            {
                int start = text.indexOf(term.word, offset);
                if (start < 0) continue;
                boundaries.add(start);
                // HanLP 明确识别为前、后缀时依照分词连写规则合并。
                if (term.word.length() == 1 && term.nature != null)
                {
                    if ("k".equals(term.nature.toString()) && start > 0
                            && Character.UnicodeScript.of(text.charAt(start - 1)) == Character.UnicodeScript.HAN)
                        boundaries.remove(start);
                }
                offset = start + term.word.length();
            }
            // 单音节重叠词连写，避免分词工具将后一字误并入其他词。
            for (int i = 1; i < text.length(); i++)
            {
                if (text.charAt(i) == text.charAt(i - 1)
                        && Character.UnicodeScript.of(text.charAt(i)) == Character.UnicodeScript.HAN
                        && boundaries.contains(i))
                {
                    boundaries.remove(i);
                    if (i + 1 < text.length() && text.charAt(i + 1) != text.charAt(i))
                        boundaries.add(i + 1);
                }
            }
            // 能愿动词与后续介词“以”分写。
            for (int i = 1; i < text.length(); i++)
                if (text.charAt(i) == '以' && "应须可该能".indexOf(text.charAt(i - 1)) >= 0)
                    boundaries.add(i);
        }

        String source = input.length() == text.length() ? input : text;
        StringBuilder output = new StringBuilder();
        boolean previousPinyin = false;
        boolean numberMode = false;
        boolean letterMode = false;
        for (int i = 0; i < text.length(); i++)
        {
            char character = source.charAt(i);
            if (character >= '①' && character <= '⑳')
            {
                int circled = character - '①' + 1;
                output.append(NUMBER_SIGN);
                for (char c : Integer.toString(circled).toCharArray())
                {
                    int dots = DIGIT_CELLS.charAt(c - '0') - 0x2800;
                    output.append((char) (0x2800 + (dots << 1)));
                }
                numberMode = false;
                letterMode = false;
                previousPinyin = false;
                continue;
            }
            int digit = arabicDigit(character);
            if (digit >= 0)
            {
                if (!numberMode)
                {
                    if (previousPinyin && boundaries.contains(i)) output.append('⠀');
                    output.append(NUMBER_SIGN);
                }
                output.append(DIGIT_CELLS.charAt(digit));
                numberMode = true;
                letterMode = false;
                previousPinyin = false;
                continue;
            }

            if (isLatinLetter(character))
            {
                int end = i + 1;
                while (end < source.length() && isLatinLetter(source.charAt(end))) end++;
                if (previousPinyin && boundaries.contains(i)) output.append('⠀');
                output.append(formatLatin(source.substring(i, end)));
                i = end - 1;
                numberMode = false;
                letterMode = true;
                previousPinyin = false;
                continue;
            }

            var reading = readings.get(i);
            if (!reading.isEmpty())
            {
                HanPinyin syllable = reading.getValue();
                boolean nextZeroInitial = i + 1 < readings.size() && !boundaries.contains(i + 1)
                        && !readings.get(i + 1).isEmpty()
                        && readings.get(i + 1).getValue().getShengmu() == HanPinyin.ShengMu.$;
                boolean retainTone = nextZeroInitial && syllable.getJiemu() == HanPinyin.JieMu.$
                        && syllable.getYunmu() == HanPinyin.YunMu.$;
                String written = format(syllable, tone, omitTone && !retainTone);
                if (tone && omitTone && !nextZeroInitial)
                {
                    if (text.charAt(i) == '的' && syllable.getTone() == 0) written = "⠙";
                    else if ((text.charAt(i) == '么' || character == '麼') && syllable.getTone() == 0) written = "⠍";
                    else if (character == '你') written = "⠝";
                    else if (character == '他') written = "⠞";
                    else if (character == '她') written = "⠞⠁";
                    else if (character == '它') written = "⠈⠞";
                }
                if (tone && omitTone && (character == '再' || character == '问' || character == '問'
                        || (character == '道' && i > 0 && text.charAt(i - 1) == '地' && syllable.getTone() == 4)))
                    written = format(syllable, true, false);
                // 即便关闭分词，数字后仍须隔开可能被读作数字的汉语盲文。
                if (letterMode || (numberMode && DIGIT_CELLS.indexOf(written.charAt(0)) >= 0)
                        || ((previousPinyin || numberMode) && boundaries.contains(i)))
                    output.append('⠀');
                output.append(written);
                numberMode = false;
                letterMode = false;
                previousPinyin = true;
                continue;
            }

            String symbol = String.valueOf(character);
            if ((character == '—' || character == '…') && i + 1 < source.length()
                    && source.charAt(i + 1) == character)
            {
                symbol += character;
                i++;
            }
            String written = PUNCTUATION.getOrDefault(symbol, symbol.equals(" ") ? "⠀" : symbol);
            if (numberMode && DIGIT_CELLS.indexOf(written.charAt(0)) >= 0) output.append('⠀');
            output.append(written);
            numberMode = false;
            letterMode = false;
            previousPinyin = false;
        }
        return output.toString();
    }

    private static String formatLatin(String word)
    {
        StringBuilder result = new StringBuilder();
        boolean allUppercase = word.length() > 1;
        for (int i = 0; i < word.length(); i++)
            allUppercase &= Character.isUpperCase(word.charAt(i));

        if (allUppercase) result.append(UPPERCASE_SIGN).append(UPPERCASE_SIGN);
        else if (Character.isLowerCase(word.charAt(0))) result.append(LOWERCASE_SIGN);

        for (int i = 0; i < word.length(); i++)
        {
            char letter = asciiLatin(word.charAt(i));
            if (!allUppercase && Character.isUpperCase(letter)) result.append(UPPERCASE_SIGN);
            result.append(LETTER_CELLS.charAt(Character.toLowerCase(letter) - 'a'));
        }
        return result.toString();
    }

    private static boolean isLatinLetter(char character)
    {
        char letter = asciiLatin(character);
        return (letter >= 'a' && letter <= 'z') || (letter >= 'A' && letter <= 'Z');
    }

    private static char asciiLatin(char character)
    {
        if ((character >= 'Ａ' && character <= 'Ｚ') || (character >= 'ａ' && character <= 'ｚ'))
            return (char) (character - 'Ａ' + 'A');
        return character;
    }

    private static int arabicDigit(char character)
    {
        if (character >= '0' && character <= '9') return character - '0';
        if (character >= '０' && character <= '９') return character - '０';
        return -1;
    }
}
