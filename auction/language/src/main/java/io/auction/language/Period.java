package io.auction.language;

public record Period(long from, long to) {
    //
    public Period {
        //
        if (from >= to) {
            throw new IllegalArgumentException("from must be before to");
        }
    }

    public boolean between() {
        //
        long now = System.currentTimeMillis();
        return (from < now && now < to);
    }

    public boolean between(long now) {
        //
        return (from < now && now < to);
    }
}
