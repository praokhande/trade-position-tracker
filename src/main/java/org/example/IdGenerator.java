package org.example;

import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {
    private final static AtomicLong id = new AtomicLong();

    public static long generateId() {
        return id.incrementAndGet();
    }


}