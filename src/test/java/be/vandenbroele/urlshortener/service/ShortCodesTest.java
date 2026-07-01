package be.vandenbroele.urlshortener.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShortCodesTest {

    // The redirect route matches [A-Za-z0-9]{6}; this guards that codes stay within that shape.
    @Test
    void generatesCodeOfConfiguredLengthAndAlphabet() {
        for (int i = 0; i < 1000; i++) {
            String code = ShortCodes.random();
            assertEquals(ShortCodes.LENGTH, code.length());
            assertTrue(code.matches("[A-Za-z0-9]+"), () -> "unexpected characters in code: " + code);
        }
    }
}
