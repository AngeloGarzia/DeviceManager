package com.devicemanager.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SecretCryptoTest {

    private final SecretCrypto crypto = new SecretCrypto("0123456789abcdef0123456789abcdef");

    @Test
    void encryptDecrypt_roundTrip() {
        String encoded = crypto.encrypt("P@ss-Windows");
        assertThat(encoded).isNotBlank().isNotEqualTo("P@ss-Windows");
        assertThat(crypto.decrypt(encoded)).isEqualTo("P@ss-Windows");
    }

    @Test
    void encrypt_blankReturnsNull() {
        assertThat(crypto.encrypt("  ")).isNull();
        assertThat(crypto.decrypt(null)).isNull();
    }
}
