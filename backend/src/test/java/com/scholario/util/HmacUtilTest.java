package com.scholario.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HmacUtilTest {

    @Test
    void hmacSha256HexProducesDeterministicLowercaseDigest() {
        String sig1 = HmacUtil.hmacSha256Hex("order_1|pay_1", "sandbox-test-key");
        String sig2 = HmacUtil.hmacSha256Hex("order_1|pay_1", "sandbox-test-key");
        String sigDifferent = HmacUtil.hmacSha256Hex("order_1|pay_2", "sandbox-test-key");

        assertEquals(64, sig1.length());
        assertEquals(sig1, sig2);
        assertNotEquals(sig1, sigDifferent);
        assertTrue(HmacUtil.constantTimeEquals(sig1, sig2));
        assertFalse(HmacUtil.constantTimeEquals(sig1, sigDifferent));
        assertFalse(HmacUtil.constantTimeEquals(null, sig1));
        assertFalse(HmacUtil.constantTimeEquals(sig1, null));
    }
}
