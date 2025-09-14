package com.learning.dropbox.service;

import com.learning.dropbox.entities.ChunkInfo;
import com.learning.dropbox.entities.FileMetadata;
import com.learning.dropbox.entities.FileStatus;
import com.learning.dropbox.spi.CdnProvider;
import com.learning.dropbox.spi.CloudStorage;
import com.learning.dropbox.spi.MetadataRepository;
import com.learning.dropbox.spi.MessageQueue;
import com.learning.dropbox.spi.Presigner;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FileService {
    private final Presigner presigner;
    private final CloudStorage storage;
    private final MetadataRepository metadataRepo;
    private final MessageQueue mq;
    private final CdnProvider cdn;

    public FileService(Presigner presigner, CloudStorage storage, MetadataRepository metadataRepo, MessageQueue mq, CdnProvider cdn) {
        this.presigner = presigner;
        this.storage = storage;
        this.metadataRepo = metadataRepo;
        this.mq = mq;
        this.cdn = cdn;
    }

    public Map<String, String> initiateUpload(String fileId, String author, long fileSize, List<String> chunkIds) {
        FileMetadata meta = new FileMetadata(fileId, author, fileSize);
        meta.setStatus(FileStatus.IN_PROGRESS);
        for (String chunkId : chunkIds) {
            meta.getChunks().add(new ChunkInfo(chunkId, 0, 0));
        }
        metadataRepo.save(meta);

        Map<String, String> presigned = new LinkedHashMap<>();
        for (String chunkId : chunkIds) {
            presigned.put(chunkId, presigner.createUploadUrl(fileId, chunkId, Duration.ofMinutes(15)));
        }
        return presigned;
    }

    public void markChunkUploaded(String fileId, String chunkId, int length) {
        Optional<FileMetadata> maybe = metadataRepo.findById(fileId);
        if (maybe.isEmpty()) throw new IllegalArgumentException("file not found");
        FileMetadata meta = maybe.get();

        List<ChunkInfo> list = meta.getChunks();
        for (int i = 0; i < list.size(); i++) {
            ChunkInfo info = list.get(i);
            if (info.getChunkId().equals(chunkId)) {
                list.set(i, new ChunkInfo(chunkId, info.getOffset(), length));
                break;
            }
        }
        meta.setLastUpdated(Instant.now());
        metadataRepo.update(meta);

        mq.publish("uploads", "chunkUploaded:" + fileId + ":" + chunkId);
    }

    public void finalizeUpload(String fileId) {
        Optional<FileMetadata> maybe = metadataRepo.findById(fileId);
        if (maybe.isEmpty()) throw new IllegalArgumentException("file not found");
        FileMetadata meta = maybe.get();
        boolean allPresent = meta.getChunks().stream().allMatch(c -> c.getLength() > 0);
        if (!allPresent) throw new IllegalStateException("not all chunks uploaded");
        meta.setStatus(FileStatus.DONE);
        meta.setLastUpdated(Instant.now());
        metadataRepo.update(meta);
        mq.publish("files", "fileUploaded:" + fileId);
        cdn.invalidate("/files/" + fileId);
    }

    public String getDownloadUrl(String fileId) {
        return storage.createDownloadUrl(fileId, Duration.ofMinutes(60));
    }
}
