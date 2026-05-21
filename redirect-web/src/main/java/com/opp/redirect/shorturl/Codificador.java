package com.opp.redirect.shorturl;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Solo codifica (Feistel + Base62).
 * - ID numérico → token
 * - Texto → token determinístico
 */
public final class Codificador {
    private final byte[] key;
    private final FeistelObfuscator feistel;

    public Codificador() {
        this.key = readSecretOrThrow();
        this.feistel = new FeistelObfuscator(this.key, 8);
    }

    public Codificador(byte[] key) {
        this.key = key.clone();
        this.feistel = new FeistelObfuscator(this.key, 8);
    }

    public static byte[] readSecretOrThrow() {
        String s = "MySuperSecretKey2025Seguro_";
         return s.getBytes(StandardCharsets.UTF_8);
    }

    /** Codifica un ID numérico. */
    public String codificar(long id) {
        return codificar(id, 1);
    }

    /** Codifica un ID numérico con source. */
    public String codificar(long id, int source) {
        long valorCompuesto = id * 100 + source;
        long obf = feistel.obfuscate(valorCompuesto);
        return Base62.encode(obf);
    }

    /** Codifica cualquier texto. */
    public String codificar(String data) {
        if (data == null) data = "";
        long msg64 = toLongDeterministico(data);
        long obf = feistel.obfuscate(msg64);
        return Base62.encode(obf);
    }

    /* Map determinista String->64 bits (no reversible). */
    private static long toLongDeterministico(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(data.getBytes(StandardCharsets.UTF_8));
            long x = 0;
            for (int i = 0; i < 8; i++) x = (x << 8) | (h[i] & 0xFF);
            return x;
        } catch (Exception e) {
            ByteBuffer bb = StandardCharsets.UTF_8.encode(data);
            long x = 1125899906842597L; // prime seed
            while (bb.hasRemaining()) x = x * 1315423911L + (bb.get() & 0xFF);
            return x;
        }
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

        long obfuscate(long v) {
            int L = (int) (v >>> 32);
            int R = (int) (v & 0xFFFFFFFFL);
            for (int r = 1; r <= rounds; r++) {
                int f = roundFunc(r, R);
                int newL = R;
                int newR = L ^ f;
                L = newL;
                R = newR;
            }
            return (((long) L) << 32) | (R & 0xFFFFFFFFL);
        }
    }

    /* ---------- Base62 ---------- */
    private static final class Base62 {
        private static final char[] ALPH =
                "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();

        static String encode(long n) {
            if (n == 0) return "0";
            BigInteger bn = BigInteger.valueOf(n);
            if (n < 0) bn = bn.add(BigInteger.ONE.shiftLeft(64)); // unsigned
            BigInteger base = BigInteger.valueOf(62);
            StringBuilder sb = new StringBuilder();
            while (bn.compareTo(BigInteger.ZERO) > 0) {
                BigInteger[] dr = bn.divideAndRemainder(base);
                sb.append(ALPH[dr[1].intValue()]);
                bn = dr[0];
            }
            return sb.reverse().toString();
        }
    }
}



