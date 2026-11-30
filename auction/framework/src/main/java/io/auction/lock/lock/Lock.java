package io.auction.lock.lock;

import java.util.concurrent.TimeUnit;

public interface Lock {
    //
    boolean acquireLock(String lockName, long waitTime, long leaseTime, TimeUnit timeUnit);
    void releaseLock(String lockName);
}
