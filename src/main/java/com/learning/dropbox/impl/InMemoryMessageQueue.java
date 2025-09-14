package com.learning.dropbox.impl;

import com.learning.dropbox.spi.MessageQueue;

public class InMemoryMessageQueue implements MessageQueue {
    @Override
    public void publish(String topic, String message) {
        System.out.println("[MQ] topic=" + topic + " message=" + message);
    }
}
