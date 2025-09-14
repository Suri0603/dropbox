package com.learning.dropbox.impl;

import com.learning.dropbox.spi.CloudStorage;
import com.learning.dropbox.spi.Presigner;

import java.time.Duration;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCloudStorage implements CloudStorage, Presigner {
    private final Map<String, Map<String, byte[]>> storage = new ConcurrentHashMap<>();

    @Override
    public String createUploadUrl(String fileId, String chunkId, Duration ttl) {
        return "presigned://upload/" + fileId + "/" + chunkId + "?ttl=" + ttl.toMillis();
    }

    @Override
    public void putChunk(String fileId, String chunkId, byte[] data) {
        storage.computeIfAbsent(fileId, k -> new ConcurrentHashMap<>())
               .put(chunkId, Arrays.copyOf(data, data.length));
        System.out.println("[Storage] Stored chunk " + chunkId + " for file " + fileId + " size=" + data.length);
    }

    @Override
    public byte[] getChunk(String fileId, String chunkId) {
        return storage.getOrDefault(fileId, Map.of()).get(chunkId);
    }

    @Override
    public String createDownloadUrl(String fileId, Duration ttl) {
        return "https://cdn.example/files/" + fileId + "?ttl=" + ttl.toMillis();
    }
}
