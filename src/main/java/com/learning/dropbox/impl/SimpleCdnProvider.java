package com.learning.dropbox.impl;

import com.learning.dropbox.spi.CdnProvider;

public class SimpleCdnProvider implements CdnProvider {
    @Override
    public void invalidate(String path) {
        System.out.println("[CDN] invalidate " + path);
    }
}
