package com.shuowen.yuzong.config;

import com.shuowen.yuzong.linguistics.pinyinv2.lac.LACPinyin;
import com.shuowen.yuzong.linguistics.pinyinv2.lac.LacKeyboardSchemeContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 5)
public class LacKeyboardSchemeFilter extends OncePerRequestFilter
{
    private static final List<String> PINYIN_PATHS = List.of(
            "/api/pinyin", "/api/proofread", "/api/edit/", "/api/ref", "/api/study", "/api/search/");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request)
    {
        String path = request.getRequestURI();
        return path == null || PINYIN_PATHS.stream().noneMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException
    {
        var scheme = "yzc".equals(request.getHeader("X-Lac-Keyboard-Scheme"))
                ? LACPinyin.KeyboardScheme.YZC : LACPinyin.KeyboardScheme.GON;
        LacKeyboardSchemeContext.set(scheme);
        try
        {
            chain.doFilter(request, response);
        }
        finally
        {
            LacKeyboardSchemeContext.clear();
        }
    }
}
