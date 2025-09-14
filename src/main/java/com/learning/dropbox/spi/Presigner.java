package com.learning.dropbox.spi;

import java.time.Duration;

public interface Presigner {
    String createUploadUrl(String fileId, String chunkId, Duration ttl);
}
