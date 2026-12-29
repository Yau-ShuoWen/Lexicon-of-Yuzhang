package com.shuowen.yuzong.ysw.alphabet.transfer;

public interface Converter
{
    record Option(String field, String label, boolean initial, String requires) {}

    record Text(String text)
    {
        public Text { requireText(text); }
    }

    static void requireText(String text)
    {
        if (text == null) throw new IllegalArgumentException("缺少转换文本");
    }

    void register(TransferRegistry registry);
}
