package com.shuowen.yuzong.ysw.alphabet.catalog;

import com.shuowen.yuzong.util.err.APIException;
import com.shuowen.yuzong.util.tuple.HTTPCode;

public enum Alphabet
{
    ScAndTc("漢語", "tc-sc", "漢語簡繁轉換", "憂鬱臺灣烏龜"),
    PinYin("漢語的拼音方案", "pinyin", "漢語拼音", "[pīn yīn]"),
    BoPoMoFo("漢語的拼音方案", "bopomofo", "注音符號", "ㄓㄨˋㄧㄣ"),
    Romatzyh("漢語的拼音方案", "romatzyh", "國語羅馬字", "[Romatzyh]"),
    Wade("漢語的拼音方案", "wade", "威妥瑪拼音", "[wei tʻo ma]"),
    Postal("漢語的拼音方案", "postal", "郵政式拼音", "[soochow]"),
    BoPoMoFo2("漢語的拼音方案", "bopomofo2", "注音第二式", "[jù yīn]"),
    TYPinyin("漢語的拼音方案", "typinyin", "通用拼音", "[jhōng wún]"),
    HanYale("漢語的拼音方案", "han-yale", "漢語耶魯拼音", "byan"),
    HanEFEO("漢語的拼音方案", "han-efeo", "法國遠東學院拼音", "[fa kouo]"),
    HanGerman("漢語的拼音方案", "han-german", "德國式拼音", "[dö guo]"),
    NationalBraille("漢語的拼音方案", "national-braille", "國家通用盲文", "⠃⠮⠄⠛⠡⠁"),
    PascalPinyin("《各地人士寄來漢語拼音文字方案彙編》", "pascal-pinyin", "帕斯卡拼音", "[PinIn]"),
    MiddleChinese("古代漢語", "middle-chinese", "中古三十六字母", "見溪群疑"),
    JianTuan("古代漢語", "jian-tuan", "尖團音", "劍≠箭"),
    HiRaGaNa("東亞文字字母", "hiragana", "日語平假名", "ひらがな"),
    KaTaKaNa("東亞文字字母", "katakana", "日語片假名", "カタカナ"),
    HanGul("東亞文字字母", "hangul", "韓語諺文", "한글"),
    VietNam("東亞文字字母", "vietnam", "越南國語字", "[Quốc Ngữ]"),
    ENGLISH("歐洲語言字母", "english", "英語字母", "[English]"),
    ENGLISHITA("歐洲語言字母", "english-ita", "英語ITA字母", "[iŋgliʃh]"),
    SuZhouCode("數字", "suzhou-code", "蘇州碼子", "〡〢〣〤"),
    RomanNumber("數字", "roman-number", "羅馬數字", "[XII]"),
    NumberSystem("數字", "number-system", "數字進制", "[0110]"),
    Bagua("符號", "bagua", "八卦", "☯"),
    UnicodeFonts("符號", "unicode-fonts", "特殊形態字母", "𝐀 𝒜 𝔸");

    public final String group;
    public final String code;
    public final String name;
    public final String example;

    Alphabet(String group, String code, String name, String example)
    {
        this.group = group;
        this.code = code;
        this.name = name;
        this.example = example;
    }

    public static Alphabet of(String code)
    {
        for (Alphabet entry : values())
            if (entry.code.equals(code)) return entry;
        throw new APIException(HTTPCode.NotFound, "字母表不存在");
    }

    public boolean editable()
    {
        return this != ScAndTc && this != UnicodeFonts;
    }
}
