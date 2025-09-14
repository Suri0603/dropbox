package com.learning.dropbox.entities;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class FileMetadata {
    private final String fileId;
    private final String author;
    private final long size;
    private final Instant createdAt;
    private Instant lastUpdated;
    private final List<ChunkInfo> chunks = new ArrayList<>();
    private FileStatus status = FileStatus.NOT_STARTED;

    public FileMetadata(String fileId, String author, long size) {
        this.fileId = fileId;
        this.author = author;
        this.size = size;
        this.createdAt = Instant.now();
        this.lastUpdated = this.createdAt;
    }

    public String getFileId() { return fileId; }
    public String getAuthor() { return author; }
    public long getSize() { return size; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastUpdated() { return lastUpdated; }
    public List<ChunkInfo> getChunks() { return chunks; }
    public FileStatus getStatus() { return status; }

    public void setLastUpdated(Instant t) { this.lastUpdated = t; }
    public void setStatus(FileStatus status) { this.status = status; }
}
