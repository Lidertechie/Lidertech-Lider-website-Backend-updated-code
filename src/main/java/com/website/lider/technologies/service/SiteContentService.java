package com.website.lider.technologies.service;

import com.website.lider.technologies.entity.SiteContent;
import com.website.lider.technologies.repository.SiteContentRepository;
import com.website.lider.technologies.security.DataCipher;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ObjectNode;

@Service
public class SiteContentService {
  public static class Conflict extends RuntimeException {}

  private final SiteContentRepository repo;
  private final ObjectMapper mapper;
  private final DataCipher cipher;

  public SiteContentService(SiteContentRepository repo, ObjectMapper mapper, DataCipher cipher) {
    this.repo = repo;
    this.mapper = mapper;
    this.cipher = cipher;
  }

  private SiteContent initial() {
    try {
      String seed =
          new ClassPathResource("site-content-seed.json")
              .getContentAsString(StandardCharsets.UTF_8);
      return repo.saveAndFlush(new SiteContent(1L, cipher.encryptText(seed)));
    } catch (java.io.IOException ex) {
      throw new IllegalStateException("Content seed unavailable", ex);
    }
  }

  private SiteContent current() {
    return repo.findById(1L).orElseGet(this::initial);
  }

  private JsonNode parse(String s) {
    try {
      return mapper.readTree(cipher.decryptText(s));
    } catch (Exception ex) {
      throw new IllegalStateException("Invalid stored content");
    }
  }

  @Transactional
  public JsonNode published() {
    return parse(current().getPublished());
  }

  @Transactional
  public Map<String, Object> state() {
    SiteContent c = current();
    return Map.of(
        "version",
        c.getVersion(),
        "draft",
        parse(c.getDraft()),
        "published",
        parse(c.getPublished()));
  }

  private static void require(boolean value) {
    if (!value) throw new IllegalArgumentException("Check product, banner and portal fields.");
  }

  private static boolean text(JsonNode n, int max, boolean required) {
    return n != null
        && n.isTextual()
        && n.asText().length() <= max
        && (!required || !n.asText().isBlank());
  }

  private static boolean media(JsonNode n) {
    return n == null
        || n.isNull()
        || n.isTextual()
            && (n.asText().isEmpty() || n.asText().matches("/api/site-media/[a-f0-9]{32}[.]png"));
  }

  private void validate(JsonNode content) {
    require(content != null && content.isObject());
    JsonNode products = content.get("products"), banners = content.get("banners");
    require(products != null && products.isArray() && products.size() <= 200);
    require(banners != null && banners.isArray() && banners.size() >= 1 && banners.size() <= 5);
    Set<String> slugs = new HashSet<>();
    for (JsonNode p : products) {
      require(
          p.isObject()
              && text(p.get("slug"), 160, true)
              && p.path("slug").asText().matches("[a-z0-9]+(?:-[a-z0-9]+)*")
              && slugs.add(p.path("slug").asText()));
      require(
          text(p.get("name"), 160, true)
              && text(p.get("category"), 160, true)
              && text(p.get("description"), 5000, true));
      require(
          Set.of("impulz", "lider").contains(p.path("group").asText()) && media(p.get("logoUrl")));
      require(p.path("features").isArray() && p.path("aliases").isArray());
      for (JsonNode f : p.path("features")) require(text(f, 500, false));
      for (JsonNode f : p.path("aliases")) require(text(f, 500, false));
      ((ObjectNode) p).put("path", "/products/portfolio/" + p.path("slug").asText());
    }
    for (JsonNode b : banners) {
      String path = b.path("path").asText();
      require(
          b.isObject()
              && text(b.get("title"), 160, true)
              && text(b.get("label"), 100, true)
              && text(b.get("description"), 600, true)
              && text(b.get("action"), 100, true)
              && text(b.get("path"), 500, true)
              && path.startsWith("/")
              && !path.startsWith("//")
              && !path.contains("\\")
              && text(b.get("image"), 160, true)
              && b.path("image").asText().matches("[a-z0-9-]+")
              && media(b.get("imageUrl")));
    }
    JsonNode about = content.get("about");
    if (about != null) {
      require(about.isObject());
      for (String key : List.of("title", "intro", "approach", "portfolio", "presence"))
        require(text(about.get(key), 3000, true));
    }
    JsonNode u = content.get("supportUrl");
    require(text(u, 1000, false));
    if (!u.asText().isEmpty()) {
      try {
        URI uri = URI.create(u.asText());
        require(
            "https".equalsIgnoreCase(uri.getScheme())
                && uri.getHost() != null
                && uri.getUserInfo() == null);
      } catch (IllegalArgumentException ex) {
        throw new IllegalArgumentException("Use a valid HTTPS portal URL.");
      }
    }
    require(content.toString().length() <= 3000000);
  }

  @Transactional
  public Map<String, Object> update(long version, JsonNode value, boolean publish) {
    validate(value);
    if (repo.findById(1L).isEmpty()) initial();
    SiteContent c = repo.lockById(1L).orElseThrow();
    if (c.getVersion() != version) throw new Conflict();
    c.update(cipher.encryptText(value.toString()), publish);
    repo.flush();
    return Map.of("version", c.getVersion());
  }
}
