package io.auction.lock.lock;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedisLock implements Lock {
    //
    private static final Logger logger = LoggerFactory.getLogger(RedisLock.class);
    //
    private final RedissonClient redissonClient;

    public RedisLock(RedissonClient redissonClient) {
        //
        this.redissonClient = redissonClient;
    }

    @Override
    public boolean acquireLock(String lockName, long waitTime, long leaseTime, TimeUnit timeUnit) {
        //
        RLock lock = this.redissonClient.getLock(lockName);
        try {
            boolean lockAcquired = lock.tryLock(waitTime, leaseTime, timeUnit);

            if (lockAcquired) {
                logger.debug("lock acquired.");
                return true;
            }
            return false;
        } catch (InterruptedException | IllegalMonitorStateException e) {
            return false;
        }
    }

    @Override
    public void releaseLock(String lockName) {
        //
        RLock lock = this.redissonClient.getLock(lockName);
        if (lock.isLocked()) {
            lock.unlock();
        }
        logger.debug("lock released.");
    }

}
