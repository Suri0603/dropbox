package com.learning.dropbox.spi;

import com.learning.dropbox.entities.FileMetadata;
import java.util.Optional;

public interface MetadataRepository {
    void save(FileMetadata meta);
    Optional<FileMetadata> findById(String fileId);
    void update(FileMetadata meta);
}
