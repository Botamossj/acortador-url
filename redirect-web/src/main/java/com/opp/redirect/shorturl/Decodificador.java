package com.opp.redirect.shorturl;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;

/**
 * Decodifica tokens generados por Codificador (sin HMAC).
 * token (Base62(obf)) -> Base62.decode -> deobfuscate -> long
 */
public final class Decodificador {
    private final byte[] key;
    private final FeistelObfuscator feistel;

    public Decodificador() {
        this.key = readSecretOrThrow();
        this.feistel = new FeistelObfuscator(this.key, 8);
    }

    public Decodificador(byte[] key) {
        this.key = key.clone();
        this.feistel = new FeistelObfuscator(this.key, 8);
    }

    public static byte[] readSecretOrThrow() {
        String s = "MySuperSecretKey2025Seguro_";
        return s.getBytes(StandardCharsets.UTF_8);
    }

    /** Devuelve el valor 64-bit original (interpretado como ID para la BD). */
    public long verifyAndExtract(String token) {
        if (token == null || token.isEmpty()) throw new IllegalArgumentException("token inválido");
        long obf = Base62.decode(token);
        return feistel.deobfuscate(obf);
    }

    /* ---------- Feistel ---------- */
    private static final class FeistelObfuscator {
        private final byte[] key;
        private final int rounds;

        FeistelObfuscator(byte[] key, int rounds) {
            if (key == null || key.length == 0) throw new IllegalArgumentException("key required");
            if (rounds < 2) throw new IllegalArgumentException("rounds >= 2 required");
            this.key = key.clone();
            this.rounds = rounds;
        }

        private int roundFunc(int roundIndex, int right) {
            int acc = roundIndex ^ right;
            for (int i = 0; i < key.length; i++) {
                acc = Integer.rotateLeft(acc ^ (key[i] & 0xFF), (i % 16));
            }
            return acc;
        }

        long deobfuscate(long v) {
            int L = (int) (v >>> 32);
            int R = (int) (v & 0xFFFFFFFFL);
            for (int r = rounds; r >= 1; r--) {
                int f = roundFunc(r, L);
                int newR = L;
                int newL = R ^ f;
                L = newL;
                R = newR;
            }
            return (((long) L) << 32) | (R & 0xFFFFFFFFL);
        }
    }

    /* ---------- Base62 ---------- */
    private static final class Base62 {
        private static final char[] ALPH = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();
        private static final int[] REV = new int[128];

        static {
            java.util.Arrays.fill(REV, -1);
            for (int i = 0; i < ALPH.length; i++) REV[ALPH[i]] = i;
        }

        static long decode(String s) {
            if (s == null || s.isEmpty()) throw new IllegalArgumentException("base62 inválido");
            BigInteger bn = BigInteger.ZERO;
            BigInteger base = BigInteger.valueOf(62);
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                int v = (c < 128) ? REV[c] : -1;
                if (v < 0) throw new IllegalArgumentException("base62 inválido");
                bn = bn.multiply(base).add(BigInteger.valueOf(v));
            }
            BigInteger two64 = BigInteger.ONE.shiftLeft(64);
            if (bn.compareTo(two64) >= 0) throw new IllegalArgumentException("base62 value too large");
            return bn.longValue();
        }
    }
}
