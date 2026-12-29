package com.website.lider.technologies;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.website.lider.technologies.entity.User;
import com.website.lider.technologies.enums.UserRole;
import com.website.lider.technologies.repository.ControlSettingsRepository;
import com.website.lider.technologies.repository.UserRepository;
import com.website.lider.technologies.security.DataCipher;
import com.website.lider.technologies.service.ControlAuthService;
import com.website.lider.technologies.utility.JwtUtil;
import java.util.Optional;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;

class ControlAuthServiceTest {
  @Test
  void codeIsRequiredAndSingleUse() {
    var users = mock(UserRepository.class);
    var passwords = mock(PasswordEncoder.class);
    var mail = mock(JavaMailSender.class);
    var jwt = mock(JwtUtil.class);
    var admin = new User("Admin", "admin@example.com", "hash", UserRole.ADMIN);
    admin.setId(1L);
    when(users.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
    when(passwords.matches("password", "hash")).thenReturn(true);
    when(jwt.generateControlToken(admin.getEmail(), 1L)).thenReturn("verified");
    var service =
        new ControlAuthService(
            users,
            passwords,
            mail,
            jwt,
            mock(ControlSettingsRepository.class),
            new DataCipher("AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8="),
            "no-reply@example.com",
            "recipient@example.com",
            "test-pin");
    var challenge = service.begin(admin.getEmail(), "password", "127.0.0.1");
    var message = ArgumentCaptor.forClass(SimpleMailMessage.class);
    verify(mail).send(message.capture());
    assertEquals("recipient@example.com", message.getValue().getTo()[0]);
    var matcher = Pattern.compile("[0-9]{6}").matcher(message.getValue().getText());
    assertTrue(matcher.find());
    String code = matcher.group(), id = challenge.get("challengeId");
    assertFalse(challenge.containsKey("code"));
    assertThrows(
        ControlAuthService.Failure.class,
        () -> service.verify(id, code.equals("000000") ? "111111" : "000000", "127.0.0.1"));
    assertEquals("verified", service.verify(id, code, "127.0.0.1"));
    assertThrows(ControlAuthService.Failure.class, () -> service.verify(id, code, "127.0.0.1"));
  }

  @Test
  void nonAdminCannotRequestCode() {
    var users = mock(UserRepository.class);
    var user = new User("User", "user@example.com", "hash", UserRole.USER);
    when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
    var mail = mock(JavaMailSender.class);
    var service =
        new ControlAuthService(
            users,
            mock(PasswordEncoder.class),
            mail,
            mock(JwtUtil.class),
            mock(ControlSettingsRepository.class),
            new DataCipher("AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8="),
            "no-reply@example.com",
            "recipient@example.com",
            "test-pin");
    assertThrows(
        ControlAuthService.Failure.class,
        () -> service.begin(user.getEmail(), "password", "127.0.0.1"));
    verifyNoInteractions(mail);
  }

  @Test
  void recipientChangeRequiresPasswordPinAndFreshCode() {
    var users = mock(UserRepository.class);
    var passwords = mock(PasswordEncoder.class);
    var mail = mock(JavaMailSender.class);
    var settings = mock(ControlSettingsRepository.class);
    var admin = new User("Admin", "admin@example.com", "hash", UserRole.ADMIN);
    admin.setId(1L);
    when(users.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
    when(passwords.matches("password", "hash")).thenReturn(true);
    var cipher = new DataCipher("AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8=");
    var service =
        new ControlAuthService(
            users,
            passwords,
            mail,
            mock(JwtUtil.class),
            settings,
            cipher,
            "no-reply@example.com",
            "recipient@example.com",
            "secret-pin");
    assertThrows(
        ControlAuthService.Failure.class,
        () ->
            service.beginRecipientChange(
                admin.getEmail(), "password", "wrong", "new@example.com", "ip"));
    verifyNoInteractions(mail);
    var challenge =
        service.beginRecipientChange(
            admin.getEmail(), "password", "secret-pin", "new@example.com", "ip");
    var message = ArgumentCaptor.forClass(SimpleMailMessage.class);
    verify(mail).send(message.capture());
    assertEquals("recipient@example.com", message.getValue().getTo()[0]);
    var matcher = Pattern.compile("[0-9]{6}").matcher(message.getValue().getText());
    assertTrue(matcher.find());
    String id = challenge.get("challengeId"), code = matcher.group();
    assertThrows(ControlAuthService.Failure.class, () -> service.verify(id, code, "ip"));
    challenge =
        service.beginRecipientChange(
            admin.getEmail(), "password", "secret-pin", "new@example.com", "ip");
    verify(mail, times(2)).send(message.capture());
    matcher = Pattern.compile("[0-9]{6}").matcher(message.getValue().getText());
    assertTrue(matcher.find());
    String changeId = challenge.get("challengeId"), changeCode = matcher.group();
    service.finishRecipientChange(admin.getEmail(), changeId, changeCode, "ip");
    var saved =
        ArgumentCaptor.forClass(com.website.lider.technologies.entity.ControlSettings.class);
    verify(settings).save(saved.capture());
    assertEquals(
        "new@example.com",
        cipher.decryptString(saved.getValue().getOtpEmail(), "control-otp-email"));
    assertThrows(
        ControlAuthService.Failure.class,
        () -> service.finishRecipientChange(admin.getEmail(), changeId, changeCode, "ip"));
  }
}
