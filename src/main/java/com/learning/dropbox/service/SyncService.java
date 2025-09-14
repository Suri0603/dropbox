package com.learning.dropbox.service;

import com.learning.dropbox.spi.MetadataRepository;

public class SyncService {
    private final MetadataRepository metadataRepo;
    public SyncService(MetadataRepository metadataRepo) { this.metadataRepo = metadataRepo; }

    // TODO : Poll from mq. Automatic sync.
    public void onMessage(String topic, String message) {
        System.out.println("[Sync] Received on " + topic + " -> " + message);
        // TBD: pass to client.
    }

    // TODO : Manual sync (GET call)
}
