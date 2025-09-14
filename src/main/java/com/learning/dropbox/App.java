package com.learning.dropbox;

import com.learning.dropbox.impl.InMemoryCloudStorage;
import com.learning.dropbox.impl.InMemoryMetadataRepository;
import com.learning.dropbox.impl.InMemoryMessageQueue;
import com.learning.dropbox.impl.SimpleCdnProvider;
import com.learning.dropbox.service.ClientChunker;
import com.learning.dropbox.service.FileService;
import com.learning.dropbox.service.SyncService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class App {
    public static void main(String[] args) {
        InMemoryCloudStorage cloud = new InMemoryCloudStorage();
        InMemoryMetadataRepository metadataRepo = new InMemoryMetadataRepository();
        InMemoryMessageQueue mq = new InMemoryMessageQueue();
        SimpleCdnProvider cdn = new SimpleCdnProvider();

        FileService fileService = new FileService(cloud, cloud, metadataRepo, mq, cdn);
        SyncService syncService = new SyncService(metadataRepo);

        ClientChunker chunker = new ClientChunker(4 * 1024);
        byte[] fileBytes = "This is an example file content that will be chunked and uploaded.".getBytes();
        Map<String, byte[]> chunks = chunker.chunkFile(fileBytes);
        String fileId = UUID.randomUUID().toString();
        String author = "suri@example.com";
        List<String> chunkIds = new ArrayList<>(chunks.keySet());

        var presigned = fileService.initiateUpload(fileId, author, fileBytes.length, chunkIds);
        System.out.println("Presigned URLs: " + presigned);

        for (Map.Entry<String, byte[]> e : chunks.entrySet()) {
            String chunkId = e.getKey();
            byte[] data = e.getValue();
            cloud.putChunk(fileId, chunkId, data);
            fileService.markChunkUploaded(fileId, chunkId, data.length);
            syncService.onMessage("uploads", "chunkUploaded:" + fileId + ":" + chunkId);
        }

        fileService.finalizeUpload(fileId);
        String downloadUrl = fileService.getDownloadUrl(fileId);
        System.out.println("Download URL: " + downloadUrl);
    }
}
