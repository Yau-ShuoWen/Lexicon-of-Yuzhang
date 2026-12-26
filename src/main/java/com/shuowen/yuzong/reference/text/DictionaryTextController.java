package com.shuowen.yuzong.reference.text;

import com.shuowen.yuzong.util.tuple.APIResponse;
import com.shuowen.yuzong.util.tuple.HTTPCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/admin/dictionary-text")
public class DictionaryTextController
{
    private final DictionaryTextStore store;

    public DictionaryTextController(@Value("${dictionary.text.directory:data/dictionary-text}") String directory)
    {
        store = new DictionaryTextStore(Path.of(directory));
    }

    @GetMapping
    public APIResponse<DictionaryTextStore.Copy> read() throws IOException
    {
        return APIResponse.success(store.read());
    }

    @PostMapping("/sync")
    public APIResponse<DictionaryTextStore.Copy> sync()
    {
        try
        {
            return APIResponse.success(store.sync());
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            return APIResponse.failure(HTTPCode.InternalError, "同步中断");
        }
        catch (IOException e)
        {
            return APIResponse.failure(HTTPCode.InternalError, "同步失败，请检查 GitHub 连接及本地目录权限");
        }
    }
}
