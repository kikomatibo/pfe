package tn.afroser.wfm.identity.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PasswordGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String LOWER = "abcdefghjkmnpqrstuvwxyz";
    private static final String UPPER = "ABCDEFGHJKMNPQRSTUVWXYZ";
    private static final String DIGITS = "23456789";
    private static final String SPECIAL = "@#$%&*!?";

    private static final int DEFAULT_LENGTH = 14;

    private PasswordGenerator() {
        // utility class
    }

    public static String generate() {
        return generate(DEFAULT_LENGTH);
    }

    public static String generate(int length) {
        if (length < 8) {
            throw new IllegalArgumentException("Password length must be >= 8");
        }

        List<Character> chars = new ArrayList<>();

        // guarantee complexity
        chars.add(randomChar(LOWER));
        chars.add(randomChar(UPPER));
        chars.add(randomChar(DIGITS));
        chars.add(randomChar(SPECIAL));

        String all = LOWER + UPPER + DIGITS + SPECIAL;
        for (int i = chars.size(); i < length; i++) {
            chars.add(randomChar(all));
        }

        // shuffle to avoid predictable positions
        Collections.shuffle(chars, RANDOM);

        StringBuilder password = new StringBuilder();
        for (char c : chars) {
            password.append(c);
        }

        return password.toString();
    }

    private static char randomChar(String source) {
        return source.charAt(RANDOM.nextInt(source.length()));
    }
}

