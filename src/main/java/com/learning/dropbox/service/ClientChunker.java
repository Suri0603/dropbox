package com.learning.dropbox.service;

import com.learning.dropbox.util.HashUtil;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public class ClientChunker {
    private final int chunkSize;

    public ClientChunker(int chunkSize) {
        this.chunkSize = chunkSize;
    }

    public Map<String, byte[]> chunkFile(byte[] bytes) {
        Map<String, byte[]> out = new LinkedHashMap<>();
        int offset = 0;
        while (offset < bytes.length) {
            int len = Math.min(chunkSize, bytes.length - offset);
            byte[] chunk = Arrays.copyOfRange(bytes, offset, offset + len);
            out.put(HashUtil.hash(chunk), chunk);
            offset += len;
        }
        return out;
    }
}
