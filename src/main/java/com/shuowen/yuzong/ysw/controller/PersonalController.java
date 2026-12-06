package com.shuowen.yuzong.ysw.controller;

import com.shuowen.yuzong.util.map.KV;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.tuple.APIResponse;
import com.shuowen.yuzong.media.image.ImageVO;
import com.shuowen.yuzong.ysw.data.mapper.PersonalMapper;
import com.shuowen.yuzong.ysw.data.mapper.YswHomeRevisionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping ("/api/personal/")
public class PersonalController
{
    @Autowired
    PersonalMapper m;

    @Autowired
    YswHomeRevisionMapper revisions;

    @Autowired
    YswHomeImages homeImages;

    public record HomeContent(String sc, String tc, Map<String, ImageVO> images) {}

    @GetMapping ("/hello")
    public APIResponse<HomeContent> greeting()
    {
        YswHomeRevisionMapper.Revision latest = revisions.latest();
        if (latest != null) return APIResponse.success(new HomeContent(latest.sc(), latest.tc(), homeImages.resolve(latest.sc(), latest.tc())));

        String text = KV.get("website-greeting:ysw");
        if (text == null || text.isBlank()) return APIResponse.success(new HomeContent("", "", Map.of()));
        ScTcText pair = new ScTcText(text);
        String sc = pair.getSc().toString();
        String tc = pair.getTc().toString();
        return APIResponse.success(new HomeContent(sc, tc, homeImages.resolve(sc, tc)));
    }

//    @GetMapping ("/dict/search/{l}")
//    public List<Cipher> query(@PathVariable Language l, @RequestParam String q)
//    {
//        return Cipher.listOf(m.search(q), l);
//    }
}
