package com.learning.dropbox.util;

public final class HashUtil {
    private HashUtil() {}
    public static String hash(byte[] data) {
        int h = 1;
        for (byte b : data) h = 31*h + (b & 0xff);
        return Integer.toHexString(h);
    }
}
