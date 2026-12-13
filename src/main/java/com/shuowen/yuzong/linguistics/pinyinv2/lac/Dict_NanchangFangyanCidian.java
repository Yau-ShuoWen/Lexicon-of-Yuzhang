package com.shuowen.yuzong.linguistics.pinyinv2.lac;

import com.shuowen.yuzong.linguistics.pinyinv2.DictCode;
import com.shuowen.yuzong.util.tuple.Maybe;

/**
 * 《南昌方言词典》的记音规则。
 */
public final class Dict_NanchangFangyanCidian extends LACNormalDict
{
    public static final Dict_NanchangFangyanCidian INSTANCE = new Dict_NanchangFangyanCidian();

    static final YunSupport SUPPORT = YunSupport.of(
            "a", "o", "ë", "ọ", "ı",
            "i", "ia", "ië",
            "u", "ua", "uo", "uë",
            "ü", "üë",

            "ai", "oi", "ẹi",
            "ëi", "ui", "uai",
            "au", "iu", "ëu", "ẹu", "iëu",

            "an", "uan", "on", "uon", "üon",
            "ën", "iën", "ẹn", "in", "un", "ün",
            "aŋ", "iaŋ", "uaŋ", "oŋ", "ioŋ", "uoŋ", "uŋ", "iuŋ",

            "at", "uat", "ot", "uot", "üot",
            "ët", "iët", "uët", "ẹt", "it", "ut", "üt",
            "ak", "iak", "uak", "ok", "iok", "uok", "uk", "iuk"
    );

    private Dict_NanchangFangyanCidian()
    {
    }

    @Override
    public DictCode code()
    {
        return DictCode.NCDICT;
    }

    // Dandu  ：标准实现
    // ShengMu：标准实现
    // JieMu  ：标准实现

    String handleYunMu(LACPinyin.YunMu yunmu, LACPinyin.YunWei yunwei)
    {
        return switch (yunmu)
        {
            case $ -> "";
            case ı -> "ɿ";
            case a -> "a";
            case o -> switch (yunwei)
            {
                case ŋ, k -> "ɔ";
                default -> "o";
            };

            case ë -> switch (yunwei)
            {
                case u, n, t -> "ε";
                default -> "e";
            };
            case ẹ -> "ɨ";
            case ọ -> "ɵ";
            case u -> "u";
        };
    }

    @Override
    protected String handleYun(LACPinyin.YinJie yinjie)
    {
        return handleJieMu(yinjie.getJiemu()) +
                handleYunMu(yinjie.getYunmu(), yinjie.getYunwei()) +
                handleYunWei(yinjie.getYunwei());
    }

    /**
     * 收录范围和音值计算分开：这里只回答本辞书有没有这个韵母。
     */
    @Override
    protected boolean supports(LACPinyin.YinJie syllable)
    {
        return SUPPORT.contains(syllable);
    }

    @Override
    protected Maybe<String> toneValue(LACPinyin.YinDiao tone)
    {
        return Maybe.exist(switch (tone)
        {
            case t0 -> "0";
            case t1 -> "42";
            case t2 -> "24";
            case t3 -> "213";
            case t4 -> "35";
            case t5 -> "11";
            case t6 -> "5";
            case t7 -> "2";
            case $ -> throw new IllegalStateException("无声调的已经在之前处理过，此处为不应到达的位置");
        });
    }
}
