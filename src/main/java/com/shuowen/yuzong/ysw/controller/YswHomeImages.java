package com.shuowen.yuzong.ysw.controller;

import com.shuowen.yuzong.media.image.ImageService;
import com.shuowen.yuzong.media.image.ImageVO;
import com.shuowen.yuzong.media.image.ImageMapper;
import com.shuowen.yuzong.media.image.Image;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class YswHomeImages
{
    private static final String UUID_PATTERN = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";
    private static final Pattern PICTURE = Pattern.compile("\\{p (?:[^{}\\r\\n]*?=>)?([1-9][0-9]*|" + UUID_PATTERN + ")(?:~[0-9]{2,3})?}");
    private final ImageService images;
    private final ImageMapper imageMapper;

    public YswHomeImages(ImageService images, ImageMapper imageMapper)
    {
        this.images = images;
        this.imageMapper = imageMapper;
    }

    public Map<String, ImageVO> resolve(String... texts)
    {
        return collect(false, texts);
    }

    public void validate(String... texts)
    {
        collect(true, texts);
    }

    private Map<String, ImageVO> collect(boolean strict, String... texts)
    {
        Map<String, ImageVO> found = new LinkedHashMap<>();
        for (String text : texts)
        {
            Matcher matcher = PICTURE.matcher(text == null ? "" : text);
            while (matcher.find())
            {
                String id = matcher.group(1);
                if (found.containsKey(id)) continue;
                try { found.put(id, get(id)); }
                catch (IllegalArgumentException error) { if (strict) throw error; }
            }
        }
        return found;
    }

    public ImageVO withPublicId(ImageVO image)
    {
        if (image.getObjectName() == null || !image.getObjectName().startsWith("image/manual/"))
            throw new IllegalArgumentException("首页图片不存在");
        String filename = image.getObjectName().substring("image/manual/".length());
        int dot = filename.lastIndexOf('.');
        if (dot > 0) image.setPublicId(filename.substring(0, dot));
        return image;
    }

    public ImageVO get(String id)
    {
        if (id.matches("[1-9][0-9]*")) return withPublicId(images.get(Long.valueOf(id)));
        if (!id.matches(UUID_PATTERN)) throw new IllegalArgumentException("首页图片标识无效");
        Image image = imageMapper.findManualByPublicId(id);
        if (image == null) throw new IllegalArgumentException("首页图片不存在");
        return withPublicId(images.get(image.getId()));
    }
}
