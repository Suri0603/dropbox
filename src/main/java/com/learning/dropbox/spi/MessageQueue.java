package com.learning.dropbox.spi;

public interface MessageQueue {
    void publish(String topic, String message);
}
