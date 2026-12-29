package com.website.lider.technologies;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.website.lider.technologies.entity.User;
import com.website.lider.technologies.enums.UserRole;
import com.website.lider.technologies.repository.UserRepository;
import com.website.lider.technologies.utility.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LiderTechnologiesApplicationTests {
  @Autowired MockMvc mvc;
  @Autowired UserRepository users;
  @Autowired PasswordEncoder encoder;
  @Autowired JwtUtil jwt;
  @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;

  @Test
  void publicReadsAndProtectedWrites() throws Exception {
    mvc.perform(get("/api/products")).andExpect(status().isOk());
    mvc.perform(get("/api/site-content")).andExpect(status().isOk());
    String stored =
        jdbc.queryForObject("select published_content from site_content where id=1", String.class);
    org.junit.jupiter.api.Assertions.assertFalse(stored.contains("products"));
    org.junit.jupiter.api.Assertions.assertFalse(stored.contains("LIDER"));
    mvc.perform(
            post("/api/careers/resume")
                .contentType("application/octet-stream")
                .content("%PDF-test".getBytes()))
        .andExpect(status().isServiceUnavailable());
    mvc.perform(get("/api/control/content")).andExpect(status().is4xxClientError());
    mvc.perform(post("/api/control/content/publish").contentType("application/json").content("{}"))
        .andExpect(status().is4xxClientError());
    mvc.perform(
            post("/api/products")
                .contentType("application/json")
                .content("{\"name\":\"Test\",\"code\":\"TEST\"}"))
        .andExpect(status().is4xxClientError());
    mvc.perform(get("/api/admin/dashboard/summary")).andExpect(status().is4xxClientError());
    mvc.perform(get("/api/careers/applications")).andExpect(status().is4xxClientError());
  }

  @Test
  @Transactional
  void adminAccessUsesCurrentAccountRole() throws Exception {
    User user =
        users.save(
            new User(
                "Test Admin",
                "admin-test@example.com",
                encoder.encode("test-password"),
                UserRole.ADMIN));
    String legacy = jwt.generateToken(user.getEmail(), "ADMIN", user.getId());
    mvc.perform(get("/api/admin/dashboard/summary").header("Authorization", "Bearer " + legacy))
        .andExpect(status().is4xxClientError());
    String token = jwt.generateControlToken(user.getEmail(), user.getId());
    mvc.perform(get("/api/admin/dashboard/summary").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk());
    user.setIsActive(false);
    users.saveAndFlush(user);
    mvc.perform(get("/api/admin/dashboard/summary").header("Authorization", "Bearer " + token))
        .andExpect(status().is4xxClientError());
  }
}
