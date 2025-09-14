package com.learning.dropbox.spi;

public interface CdnProvider {
    void invalidate(String path);
}
