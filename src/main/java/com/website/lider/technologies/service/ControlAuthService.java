package com.website.lider.technologies.service;

import com.website.lider.technologies.entity.ControlSettings;
import com.website.lider.technologies.enums.UserRole;
import com.website.lider.technologies.repository.ControlSettingsRepository;
import com.website.lider.technologies.repository.UserRepository;
import com.website.lider.technologies.security.DataCipher;
import com.website.lider.technologies.utility.JwtUtil;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ControlAuthService {
  public static class Failure extends RuntimeException {
    public final int status;

    public Failure(int status, String message) {
      super(message);
      this.status = status;
    }
  }

  private static class Challenge {
    final String email;
    final byte[] hash;
    final long expires;
    int attempts;
    String target;

    Challenge(String email, byte[] hash, long expires) {
      this.email = email;
      this.hash = hash;
      this.expires = expires;
    }
  }

  private record Window(long start, int count) {}

  private final Map<String, Challenge> challenges = new ConcurrentHashMap<>();
  private final Map<String, Window> limits = new ConcurrentHashMap<>();
  private final SecureRandom random = new SecureRandom();
  private final UserRepository users;
  private final PasswordEncoder passwords;
  private final JavaMailSender mail;
  private final JwtUtil jwt;
  private final String from;
  private final ControlSettingsRepository settings;
  private final String defaultRecipient;
  private final String changePin;
  private final DataCipher cipher;

  public ControlAuthService(
          UserRepository users,
          PasswordEncoder passwords,
          JavaMailSender mail,
          JwtUtil jwt,
          ControlSettingsRepository settings,
          DataCipher cipher,
          @Value("${control.mail.from:}") String from,
          @Value("${control.otp.email:krishnapandianc@gmail.com}") String defaultRecipient,
          @Value("${control.change.pin:}") String changePin) {
    this.users = users;
    this.passwords = passwords;
    this.mail = mail;
    this.jwt = jwt;
    this.from = from;
    this.settings = settings;
    this.cipher = cipher;
    this.defaultRecipient = defaultRecipient;
    this.changePin = changePin;
  }

  private String token() {
    byte[] bytes = new byte[32];
    random.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  private byte[] hash(String id, String code) {
    try {
      return MessageDigest.getInstance("SHA-256")
              .digest((id + ":" + code).getBytes(StandardCharsets.UTF_8));
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException(ex);
    }
  }

  private synchronized void rate(String key, int max) {
    long now = System.currentTimeMillis(), period = 900000L;
    challenges.entrySet().removeIf(e -> e.getValue().expires < now);
    limits.entrySet().removeIf(e -> now - e.getValue().start() >= period);
//    if (limits.size() > 20000 || challenges.size() > 10000)
//      throw new Failure(429, "Please try again later.");
    Window w = limits.get(key);
    if (w == null) limits.put(key, new Window(now, 1));
    else if (w.count() >= max) throw new Failure(429, "Please try again later.");
    else limits.put(key, new Window(w.start(), w.count() + 1));
  }

  public Map<String, String> begin(String email, String password, String ip) {
    String normalized = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    rate("ip:" + ip, 30);
    rate("email:" + normalized, 5);
    if (normalized.length() > 254 || password == null || password.length() > 256)
      throw new Failure(401, "Invalid sign-in details.");
    var user = users.findByEmail(normalized).orElse(null);
    if (user == null
            || !Boolean.TRUE.equals(user.getIsActive())
            || user.getRole() != UserRole.ADMIN
            || !passwords.matches(password, user.getPassword()))
      throw new Failure(401, "Invalid sign-in details.");
    return sendChallenge(user.getEmail(), null);
  }

  public String recipient() {
    return settings
            .findById(1L)
            .map(s -> cipher.decryptString(s.getOtpEmail(), "control-otp-email"))
            .orElse(defaultRecipient);
  }

  private Map<String, String> sendChallenge(String account, String target) {
    if (from.isBlank()) throw new Failure(503, "Admin email verification is not configured.");
    String id = token(), code = String.format(Locale.ROOT, "%06d", random.nextInt(1000000));
    Challenge c = new Challenge(account, hash(id, code), System.currentTimeMillis() + 300000);
    c.target = target;
    try {
      SimpleMailMessage message = new SimpleMailMessage();
      message.setFrom(from);
      message.setTo(recipient());
      message.setSubject("LIDER control panel verification code");
      message.setText(
              "Your sign-in or security verification code is "
                      + code
                      + ". It expires in 5 minutes. If you did not request it, ignore this email.");
      mail.send(message);
    } catch (RuntimeException ex) {
      throw new Failure(503, "Unable to send a verification code. Try again later.");
    }
    challenges.put(id, c);
    return Map.of("challengeId", id);
  }

  public Map<String, String> beginRecipientChange(
          String account, String password, String pin, String target, String ip) {
    rate("change-ip:" + ip, 20);
    rate("change-account:" + account, 5);
    var user = users.findByEmail(account).orElse(null);
    if (user == null
            || !Boolean.TRUE.equals(user.getIsActive())
            || user.getRole() != UserRole.ADMIN
            || password == null
            || password.length() > 256
            || !passwords.matches(password, user.getPassword())
            || changePin.isBlank()
            || pin == null
            || pin.length() > 32
            || !MessageDigest.isEqual(hash("pin", changePin), hash("pin", pin)))
      throw new Failure(401, "Invalid password or security PIN.");
    String email = target == null ? "" : target.trim().toLowerCase(Locale.ROOT);
    if (email.length() > 254 || !email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,63}"))
      throw new Failure(400, "Enter a valid email address.");
    return sendChallenge(account, email);
  }

  public void finishRecipientChange(String account, String id, String code, String ip) {
    rate("change-verify-ip:" + ip, 30);
    if (id == null || id.length() > 100 || code == null || !code.matches("[0-9]{6}"))
      throw new Failure(401, "Invalid or expired code.");
    Challenge c = challenges.get(id);
    if (c == null) throw new Failure(401, "Invalid or expired code.");
    synchronized (c) {
      if (c.target == null
              || !c.email.equals(account)
              || c.expires < System.currentTimeMillis()
              || c.attempts >= 5
              || !challenges.containsKey(id)) throw new Failure(401, "Invalid or expired code.");
      c.attempts++;
      if (!MessageDigest.isEqual(c.hash, hash(id, code))) {
        if (c.attempts >= 5) challenges.remove(id);
        throw new Failure(401, "Invalid or expired code.");
      }
      challenges.remove(id);
      settings.save(new ControlSettings(1L, cipher.encryptString(c.target, "control-otp-email")));
    }
  }

  public String verify(String id, String code, String ip) {
    rate("verify-ip:" + ip, 60);
    if (id == null || id.length() > 100 || code == null || !code.matches("[0-9]{6}"))
      throw new Failure(401, "Invalid or expired code.");
    Challenge c = challenges.get(id);
    if (c == null) throw new Failure(401, "Invalid or expired code.");
    synchronized (c) {
      if (c.target != null
              || c.expires < System.currentTimeMillis()
              || c.attempts >= 5
              || !challenges.containsKey(id)) {
        challenges.remove(id);
        throw new Failure(401, "Invalid or expired code.");
      }
      c.attempts++;
      if (!MessageDigest.isEqual(c.hash, hash(id, code))) {
        if (c.attempts >= 5) challenges.remove(id);
        throw new Failure(401, "Invalid or expired code.");
      }
      challenges.remove(id);
      var user = users.findByEmail(c.email).orElse(null);
      if (user == null
              || !Boolean.TRUE.equals(user.getIsActive())
              || user.getRole() != UserRole.ADMIN) throw new Failure(401, "Invalid sign-in details.");
      return jwt.generateControlToken(user.getEmail(), user.getId());
    }
  }
}
