package com.shuowen.yuzong.reference.text;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardCopyOption.*;

public class DictionaryTextStore
{
    private static final String FILE = "南昌方言詞典_校對文字.txt";
    private static final URI SOURCE = URI.create("https://raw.githubusercontent.com/Yau-ShuoWen/Dictionary-Text/main/"
            + URLEncoder.encode(FILE, UTF_8));
    private final Path file;

    public DictionaryTextStore(Path directory)
    {
        file = directory.resolve(FILE);
    }

    public record Copy(String text, long updatedAt) {}

    public synchronized Copy read() throws IOException
    {
        if (Files.notExists(file)) return null;
        return new Copy(Files.readString(file), Files.getLastModifiedTime(file).toMillis());
    }

    public synchronized Copy sync() throws IOException, InterruptedException
    {
        var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        var request = HttpRequest.newBuilder(SOURCE).timeout(Duration.ofSeconds(45)).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200 || !response.headers().firstValue("Content-Type")
                .orElse("").startsWith("text/plain"))
            throw new IOException("GitHub HTTP " + response.statusCode());

        byte[] bytes = response.body();
        String text = UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        if (text.isBlank()) throw new IOException("原文为空");

        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "dictionary-", ".tmp");
        try
        {
            Files.write(temp, bytes);
            Files.move(temp, file, ATOMIC_MOVE, REPLACE_EXISTING);
            return read();
        }
        finally
        {
            Files.deleteIfExists(temp);
        }
    }
}
