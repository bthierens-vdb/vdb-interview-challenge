package be.vandenbroele.urlshortener.service;

import java.security.SecureRandom;

/** Random base62 short-code generator. Kept separate so it can be unit-tested without Spring or a DB. */
final class ShortCodes {

    static final int LENGTH = 6;

    private static final char[] ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private ShortCodes() {
    }

    // random 6-char base62 (~56B combos) + collision retry. Switch to a counter+base62
    // encoding of the DB id if you ever need guaranteed-unique codes without the existence check.
    static String random() {
        char[] out = new char[LENGTH];
        for (int i = 0; i < LENGTH; i++) {
            out[i] = ALPHABET[RANDOM.nextInt(ALPHABET.length)];
        }
        return new String(out);
    }
}
