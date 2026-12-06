package com.shuowen.yuzong.ysw.controller;

import com.shuowen.yuzong.util.map.KV;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.tuple.APIResponse;
import com.shuowen.yuzong.media.image.ImageService;
import com.shuowen.yuzong.media.image.ImageVO;
import com.shuowen.yuzong.media.oss.OSSService;
import com.shuowen.yuzong.ysw.data.mapper.YswHomeRevisionMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/edit/ysw-home")
public class YswHomeEditController
{
    private final YswHomeRevisionMapper revisions;
    private final YswHomeImages homeImages;
    private final ImageService imageService;
    private final OSSService ossService;

    public YswHomeEditController(YswHomeRevisionMapper revisions, YswHomeImages homeImages,
                                 ImageService imageService, OSSService ossService)
    {
        this.revisions = revisions;
        this.homeImages = homeImages;
        this.imageService = imageService;
        this.ossService = ossService;
    }

    public record HomeContent(String tc) {}
    public record RevisionView(long id, String sc, String tc, LocalDateTime createdAt, Map<String, ImageVO> images) {}

    private RevisionView view(YswHomeRevisionMapper.Revision revision)
    {
        return new RevisionView(revision.id(), revision.sc(), revision.tc(), revision.createdAt(),
                homeImages.resolve(revision.sc(), revision.tc()));
    }

    @GetMapping("/history")
    public APIResponse<List<RevisionView>> history()
    {
        return APIResponse.success(revisions.history().stream().map(this::view).toList());
    }

    @PostMapping("/image")
    public APIResponse<ImageVO> uploadImage(@RequestParam("file") MultipartFile file) throws IOException
    {
        return APIResponse.success(homeImages.withPublicId(imageService.upload(file)));
    }

    @GetMapping("/image/{id}")
    public APIResponse<ImageVO> getImage(@PathVariable String id)
    {
        return APIResponse.success(homeImages.get(id));
    }

    @GetMapping("/image/{id}/original")
    public ResponseEntity<byte[]> originalImage(@PathVariable String id) throws IOException
    {
        ImageVO image = homeImages.get(id);
        MediaType type = "png".equals(image.getFormat()) ? MediaType.IMAGE_PNG
                : "webp".equals(image.getFormat()) ? MediaType.parseMediaType("image/webp") : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(type)
                .body(ossService.read(image.getObjectName()));
    }

    @PostMapping
    @Transactional
    public APIResponse<RevisionView> save(@RequestBody HomeContent content)
    {
        if (content == null || content.tc() == null || content.tc().isBlank())
            throw new IllegalArgumentException("请填写繁体正文");
        if (content.tc().length() > 100_000)
            throw new IllegalArgumentException("首页正文不能超过十万字");

        ScTcText translated = new ScTcText(content.tc());
        String sc = translated.getSc().toString();
        String tc = translated.getTc().toString();
        if (sc.length() > 100_000)
            throw new IllegalArgumentException("转换后的简体正文不能超过十万字");
        homeImages.validate(sc, tc);

        if (revisions.latest() == null)
        {
            String oldText = KV.get("website-greeting:ysw");
            if (oldText != null && !oldText.isBlank())
            {
                ScTcText old = new ScTcText(oldText);
                revisions.insert(old.getSc().toString(), old.getTc().toString());
            }
        }
        revisions.insert(sc, tc);
        return APIResponse.success(view(revisions.latest()));
    }
}
