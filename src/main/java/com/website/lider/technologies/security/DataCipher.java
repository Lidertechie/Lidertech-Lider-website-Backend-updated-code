package com.website.lider.technologies.security;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DataCipher {
  private final SecretKeySpec key;
  private final SecureRandom random = new SecureRandom();

  public DataCipher(@Value("${control.data.key}") String encodedKey) {
    byte[] bytes;
    try {
      bytes = Base64.getDecoder().decode(encodedKey);
    } catch (IllegalArgumentException ex) {
      throw new IllegalStateException("CONTROL_DATA_KEY must be base64 encoded.", ex);
    }
    if (bytes.length != 32)
      throw new IllegalStateException("CONTROL_DATA_KEY must contain 32 random bytes.");
    key = new SecretKeySpec(bytes, "AES");
  }

  public byte[] encrypt(byte[] plain, String purpose) {
    try {
      byte[] nonce = new byte[12];
      random.nextBytes(nonce);
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, nonce));
      cipher.updateAAD(purpose.getBytes(StandardCharsets.UTF_8));
      byte[] encrypted = cipher.doFinal(plain);
      return ByteBuffer.allocate(1 + nonce.length + encrypted.length)
          .put((byte) 1)
          .put(nonce)
          .put(encrypted)
          .array();
    } catch (Exception ex) {
      throw new IllegalStateException("Encryption failed.", ex);
    }
  }

  public byte[] decrypt(byte[] data, String purpose) {
    try {
      ByteBuffer buffer = ByteBuffer.wrap(data);
      if (buffer.get() != 1) throw new IllegalArgumentException("Unsupported encryption version");
      byte[] nonce = new byte[12];
      buffer.get(nonce);
      byte[] encrypted = new byte[buffer.remaining()];
      buffer.get(encrypted);
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, nonce));
      cipher.updateAAD(purpose.getBytes(StandardCharsets.UTF_8));
      return cipher.doFinal(encrypted);
    } catch (Exception ex) {
      throw new IllegalStateException("Decryption failed.", ex);
    }
  }

  public String encryptString(String text, String purpose) {
    return Base64.getEncoder()
        .encodeToString(encrypt(text.getBytes(StandardCharsets.UTF_8), purpose));
  }

  public String decryptString(String text, String purpose) {
    return new String(decrypt(Base64.getDecoder().decode(text), purpose), StandardCharsets.UTF_8);
  }

  public String encryptText(String text) {
    return Base64.getEncoder()
        .encodeToString(encrypt(text.getBytes(StandardCharsets.UTF_8), "site-content"));
  }

  public String decryptText(String text) {
    return new String(
        decrypt(Base64.getDecoder().decode(text), "site-content"), StandardCharsets.UTF_8);
  }
}
