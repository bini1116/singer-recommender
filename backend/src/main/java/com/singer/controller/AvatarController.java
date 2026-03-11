package com.singer.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

@RestController
@RequestMapping("/avatar")
public class AvatarController {

    @GetMapping("/{filename:.+}")
    public ResponseEntity<ByteArrayResource> getAvatar(@PathVariable String filename) throws IOException {
        ClassPathResource resource = new ClassPathResource("static/avatar/" + filename);
        if (!resource.exists()) {
            resource = new ClassPathResource("static/avatar/singer_default.svg");
            filename = "singer_default.svg";
        }

        byte[] bytes = StreamUtils.copyToByteArray(resource.getInputStream());
        MediaType mediaType = detectMediaType(filename, bytes);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePublic())
                .header(HttpHeaders.CONTENT_TYPE, mediaType.toString())
                .body(new ByteArrayResource(bytes));
    }

    private MediaType detectMediaType(String filename, byte[] bytes) {
        String lower = filename.toLowerCase(Locale.ROOT);
        String prefix = new String(bytes, 0, Math.min(bytes.length, 128), StandardCharsets.UTF_8).trim();

        if (prefix.startsWith("<?xml") || prefix.startsWith("<svg")) {
            return MediaType.parseMediaType("image/svg+xml");
        }
        if (lower.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (lower.endsWith(".gif")) {
            return MediaType.IMAGE_GIF;
        }
        if (lower.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        return MediaType.IMAGE_JPEG;
    }
}
