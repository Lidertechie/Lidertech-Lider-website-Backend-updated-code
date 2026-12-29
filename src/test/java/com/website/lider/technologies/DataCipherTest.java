package com.website.lider.technologies;

import static org.junit.jupiter.api.Assertions.*;

import com.website.lider.technologies.security.DataCipher;
import org.junit.jupiter.api.Test;

class DataCipherTest {
  @Test
  void authenticatedEncryptionRejectsTamperingAndWrongPurpose() {
    var cipher = new DataCipher("AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8=");
    var encrypted = cipher.encrypt("private".getBytes(), "test");
    assertArrayEquals("private".getBytes(), cipher.decrypt(encrypted, "test"));
    assertThrows(IllegalStateException.class, () -> cipher.decrypt(encrypted, "other"));
    encrypted[encrypted.length - 1] ^= 1;
    assertThrows(IllegalStateException.class, () -> cipher.decrypt(encrypted, "test"));
  }
}
