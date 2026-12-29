package com.website.lider.technologies.controller;

import com.website.lider.technologies.entity.SiteMedia;
import com.website.lider.technologies.repository.SiteMediaRepository;
import com.website.lider.technologies.security.DataCipher;
import com.website.lider.technologies.security.MalwareScanner;
import com.website.lider.technologies.service.SiteContentService;
import jakarta.servlet.http.HttpServletRequest;
import java.io.*;
import java.security.SecureRandom;
import java.util.*;
import javax.imageio.ImageIO;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
public class SiteContentController {
  private final SiteContentService content;
  private final SiteMediaRepository media;
  private final SecureRandom random = new SecureRandom();
  private final DataCipher cipher;
  private final MalwareScanner scanner;

  public SiteContentController(
      SiteContentService content,
      SiteMediaRepository media,
      DataCipher cipher,
      MalwareScanner scanner) {
    this.content = content;
    this.media = media;
    this.cipher = cipher;
    this.scanner = scanner;
  }

  public record Change(long version, JsonNode content) {}

  @GetMapping("/api/site-content")
  public ResponseEntity<JsonNode> published() {
    return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(content.published());
  }

  @GetMapping("/api/control/content")
  public Map<String, Object> state() {
    return content.state();
  }

  @PostMapping("/api/control/content/draft")
  public Map<String, Object> draft(@RequestBody Change c) {
    return content.update(c.version(), c.content(), false);
  }

  @PostMapping("/api/control/content/publish")
  public Map<String, Object> publish(@RequestBody Change c) {
    return content.update(c.version(), c.content(), true);
  }

  @PostMapping(value = "/api/control/media", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
  public Map<String, String> upload(HttpServletRequest request) throws IOException {
    int size = request.getContentLength();
    if (size <= 0 || size > 12 * 1024 * 1024)
      throw new IllegalArgumentException("Image must be under 12 MB.");
    byte[] bytes = request.getInputStream().readNBytes(12 * 1024 * 1024 + 1);
    if (bytes.length > 12 * 1024 * 1024) throw new IllegalArgumentException("Image is too large.");
    scanner.requireClean(bytes);
    try (var in = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
      var readers = ImageIO.getImageReaders(in);
      if (!readers.hasNext()) throw new IllegalArgumentException("Use PNG or JPEG.");
      var reader = readers.next();
      try {
        reader.setInput(in);
        String format = reader.getFormatName();
        if (!format.equalsIgnoreCase("png")
            && !format.equalsIgnoreCase("jpeg")
            && !format.equalsIgnoreCase("jpg"))
          throw new IllegalArgumentException("Use PNG or JPEG.");
        if ((long) reader.getWidth(0) * reader.getHeight(0) > 25000000L)
          throw new IllegalArgumentException("Image exceeds 25 megapixels.");
        var out = new ByteArrayOutputStream();
        ImageIO.write(reader.read(0), "png", out);
        byte[] id = new byte[16];
        random.nextBytes(id);
        String key = HexFormat.of().formatHex(id);
        media.save(new SiteMedia(key, cipher.encrypt(out.toByteArray(), "site-media:" + key)));
        return Map.of("url", "/api/site-media/" + key + ".png");
      } finally {
        reader.dispose();
      }
    }
  }

  @GetMapping(value = "/api/site-media/{id}.png", produces = MediaType.IMAGE_PNG_VALUE)
  public ResponseEntity<byte[]> image(@PathVariable String id) {
    if (!id.matches("[a-f0-9]{32}")) return ResponseEntity.notFound().build();
    return media
        .findById(id)
        .map(m ->
            ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .header("X-Content-Type-Options", "nosniff")
                .body(cipher.decrypt(m.getData(), "site-media:" + id)))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @ExceptionHandler(SiteContentService.Conflict.class)
  public ResponseEntity<Map<String, String>> conflict() {
    return ResponseEntity.status(409)
        .body(Map.of("error", "Another editor changed the draft. Reload before saving."));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> invalid(IllegalArgumentException ex) {
    return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
  }
}
