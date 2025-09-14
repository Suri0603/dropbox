package com.learning.dropbox.entities;

public final class ChunkInfo {
    private final String chunkId; // hash(bytes)
    private final long offset;
    private final int length;

    public ChunkInfo(String chunkId, long offset, int length) {
        this.chunkId = chunkId;
        this.offset = offset;
        this.length = length;
    }

    public String getChunkId() { return chunkId; }
    public long getOffset() { return offset; }
    public int getLength() { return length; }
}
