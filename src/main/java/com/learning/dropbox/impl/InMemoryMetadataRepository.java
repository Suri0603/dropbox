package com.learning.dropbox.impl;

import com.learning.dropbox.entities.FileMetadata;
import com.learning.dropbox.spi.MetadataRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryMetadataRepository implements MetadataRepository {
    private final Map<String, FileMetadata> store = new ConcurrentHashMap<>();

    @Override
    public void save(FileMetadata meta) {
        store.put(meta.getFileId(), meta);
    }

    @Override
    public Optional<FileMetadata> findById(String fileId) {
        return Optional.ofNullable(store.get(fileId));
    }

    @Override
    public void update(FileMetadata meta) {
        store.put(meta.getFileId(), meta);
    }
}
