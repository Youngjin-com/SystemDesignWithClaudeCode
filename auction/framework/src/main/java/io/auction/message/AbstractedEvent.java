package io.auction.message;

import io.auction.context.RequestContext;
import io.auction.language.Identity;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public abstract class AbstractedEvent {
    //
    private String messageId;
    //
    private Identity identity;
    //
    private long time;

    public AbstractedEvent() {
        //
        this.messageId = UUID.randomUUID().toString();
        this.time = System.currentTimeMillis();
        //
        if (RequestContext.request.get() != null) {
            this.identity = RequestContext.request.get().getIdentity();
        }
    }

    public abstract String identifier();

    public String messageId() {
        //
        return this.messageId;
    }

    public void messageId(String messageId) {
        //
        this.messageId = messageId;
    }

    public Identity identity() {
        //
        return this.identity;
    }

    public void identity(Identity identity) {
        //
        this.identity = identity;
    }

    public long time() {
        //
        return this.time;
    }

    public void time(long time) {
        //
        this.time = time;
    }
}
