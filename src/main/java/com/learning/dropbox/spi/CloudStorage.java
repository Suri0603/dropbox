package com.learning.dropbox.spi;

import java.time.Duration;

public interface CloudStorage {
    void putChunk(String fileId, String chunkId, byte[] data);
    byte[] getChunk(String fileId, String chunkId);
    String createDownloadUrl(String fileId, Duration ttl);
}
