package com.website.lider.technologies.controller;

import com.website.lider.technologies.entity.PrivateUpload;
import com.website.lider.technologies.repository.PrivateUploadRepository;
import com.website.lider.technologies.security.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.*;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PrivateUploadController {
  private final PrivateUploadRepository uploads;
  private final DataCipher cipher;
  private final MalwareScanner scanner;
  private final SecureRandom random = new SecureRandom();
  private final Map<String, int[]> limits = new ConcurrentHashMap<>();
  private long window = System.currentTimeMillis() / 900000;

  public PrivateUploadController(
      PrivateUploadRepository uploads, DataCipher cipher, MalwareScanner scanner) {
    this.uploads = uploads;
    this.cipher = cipher;
    this.scanner = scanner;
  }

  private synchronized void limit(String ip) {
    long now = System.currentTimeMillis() / 900000;
    if (now != window) {
      limits.clear();
      window = now;
    }
    if (limits.size() > 10000) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
    int[] count = limits.computeIfAbsent(ip, k -> new int[1]);
    if (++count[0] > 10) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
  }

  @PostMapping(value = "/api/careers/resume", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
  public Map<String, String> upload(HttpServletRequest request) throws IOException {
    limit(request.getRemoteAddr());
    int length = request.getContentLength();
    if (length < 5 || length > 5 * 1024 * 1024)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PDF must be under 5 MB.");
    byte[] data = request.getInputStream().readNBytes(5 * 1024 * 1024 + 1);
    if (data.length > 5 * 1024 * 1024
        || data.length < 5
        || data[0] != '%'
        || data[1] != 'P'
        || data[2] != 'D'
        || data[3] != 'F'
        || data[4] != '-')
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload a PDF file.");
    scanner.requireClean(data);
    byte[] id = new byte[16];
    random.nextBytes(id);
    String key = HexFormat.of().formatHex(id);
    uploads.save(new PrivateUpload(key, cipher.encrypt(data, "private-upload:" + key)));
    return Map.of("url", "/api/control/uploads/" + key);
  }

  @GetMapping("/api/control/uploads/{id}")
  public ResponseEntity<byte[]> download(@PathVariable String id) {
    if (!id.matches("[a-f0-9]{32}")) return ResponseEntity.notFound().build();
    return uploads
        .findById(id)
        .map(u ->
            ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"resume.pdf\"")
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.noStore())
                .body(cipher.decrypt(u.getData(), "private-upload:" + id)))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }
}
