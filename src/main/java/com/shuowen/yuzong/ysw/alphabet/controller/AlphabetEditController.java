package com.shuowen.yuzong.ysw.alphabet.controller;

import com.shuowen.yuzong.ysw.alphabet.dto.EditData;
import com.shuowen.yuzong.ysw.alphabet.service.AlphabetEditService;
import com.shuowen.yuzong.util.tuple.APIResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alphabet/edit")
public class AlphabetEditController
{
    private final AlphabetEditService service;

    public AlphabetEditController(AlphabetEditService service) { this.service = service; }

    @GetMapping("/{code}")
    public APIResponse<EditData> load(@PathVariable String code,
                                     @RequestHeader(value = "X-Auth-Token", required = false) String token)
    {
        return APIResponse.success(service.load(code, token));
    }

    @PutMapping("/{code}")
    public APIResponse<Void> save(@PathVariable String code, @RequestBody EditData data,
                                  @RequestHeader(value = "X-Auth-Token", required = false) String token)
    {
        service.save(code, token, data);
        return APIResponse.success();
    }
}
