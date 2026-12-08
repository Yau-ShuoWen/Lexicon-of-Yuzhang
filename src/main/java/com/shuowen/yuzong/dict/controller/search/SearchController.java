package com.shuowen.yuzong.dict.controller.search;

import com.shuowen.yuzong.dict.ciyu.CiyuService;
import com.shuowen.yuzong.dict.ciyu.data.CiyuShow;
import com.shuowen.yuzong.dict.data.domain.IPA.IPASyllStyle;
import com.shuowen.yuzong.dict.data.domain.IPA.IPAToneStyle;
import com.shuowen.yuzong.dict.data.dto.SearchResult;
import com.shuowen.yuzong.dict.hanzi.domain.HanziShow;
import com.shuowen.yuzong.dict.hanzi.service.HanziService;
import com.shuowen.yuzong.dict.pinyin.data.PinyinConfig;
import com.shuowen.yuzong.util.core.Dialect;
import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.ext.list.ListTool;
import com.shuowen.yuzong.util.err.APIException;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.text.DictionaryVariants;
import com.shuowen.yuzong.util.text.DictionaryCharacterForms;
import com.shuowen.yuzong.util.text.UChar;
import com.shuowen.yuzong.util.text.UString;
import com.shuowen.yuzong.util.tuple.APIResponse;
import com.shuowen.yuzong.util.tuple.HTTPCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping ("/api/search/")
public class SearchController
{
    @Autowired
    HanziService h;

    @Autowired
    CiyuService c;

    @Autowired
    RandomSearchService randomSearch;

    /**
     * 适用于搜索时候整合所有信息列成一个列表供选择，所以这里的结果集是可插拔的
     */
    @GetMapping ("{l}/{d}/query")
    public APIResponse<List<List<SearchResult>>> search(@PathVariable Dialect d, @PathVariable Language l, @RequestParam UString query)
    {
        if (query.contentEquals("random")) return APIResponse.success(List.of(randomSearch.draw(l, d)));

        query = UString.of(normalizeSearchQuery(query.toString()));

        var hanzi = h.getHanziSearchInfo(query, l, d);
        var ciyu = c.getCiyuSearchInfo(query, l, d);

        List<List<SearchResult>> ans = new ArrayList<>();
        ans.add(ListTool.merge(hanzi, ciyu.getLeft()));
        ans.add(ciyu.getRight());

        return APIResponse.success(ans);
    }

    /**
     * 查询具体汉字信息
     */
    @GetMapping ("{l}/{d}/hanzi")
    public APIResponse<HanziShow> hanziSearch(
            @PathVariable Dialect d, @PathVariable Language l, @RequestParam String query,
            @RequestParam IPASyllStyle syllableStyle,
            @RequestParam IPAToneStyle toneStyle
    )
    {
        if (query.codePointCount(0, query.length()) != 1)
            throw new APIException(HTTPCode.NotFound, ScTcText.get("沒有查到漢字", l).toString());
        try
        {
            return APIResponse.success(h.getHanziDetailInfo(
                    UChar.of(normalizeSearchQuery(query)), l, d, new PinyinConfig(l, d, syllableStyle, toneStyle)
            ));
        } catch (NoSuchElementException e)
        {
            throw new APIException(HTTPCode.NotFound, ScTcText.get("沒有查到漢字", l).toString());
        }
    }

    @GetMapping ("{l}/{d}/ciyu")
    public APIResponse<CiyuShow> ciyuSearch(
            @PathVariable Dialect d, @PathVariable Language l, @RequestParam UString query,
            @RequestParam IPASyllStyle syllableStyle,
            @RequestParam IPAToneStyle toneStyle
    )
    {
        try
        {
            return APIResponse.success(c.getCiyuDetailInfo(
                    UString.of(normalizeSearchQuery(query.toString())), l, d,
                    new PinyinConfig(l, d, syllableStyle, toneStyle)
            ));
        } catch (NoSuchElementException e)
        {
            throw new APIException(HTTPCode.NotFound, ScTcText.get("沒有查到詞語", l).toString());
        }
    }

    private static String normalizeSearchQuery(String query)
    {
        String internal = DictionaryVariants.normalizeQuery(query);
        query.codePoints().forEach(cp -> {
            String character = new String(Character.toChars(cp));
            var reviewed = DictionaryCharacterForms.find(character);
            if (reviewed != null)
                System.out.printf("[简繁异体/搜索] 输入字=%s 规则依据=%s 简体=%s 繁体=%s 异体=%s%n",
                        character, reviewed.source(), reviewed.forms().simplified(),
                        reviewed.forms().traditional(), reviewed.forms().variants());
            else if (DictionaryVariants.entry(character) != null)
                System.out.printf("[简繁异体/搜索] 输入字=%s 试点异体主字=%s%n",
                        character, DictionaryVariants.entry(character).traditional());
        });
        if (!internal.equals(query))
            System.out.printf("[简繁异体/搜索] 输入=%s 内部查询=%s%n", query, internal);
        return internal;
    }
}
