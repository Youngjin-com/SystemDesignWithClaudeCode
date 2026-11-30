package io.auction.context;

public class RequestContext {
    //
    public static ThreadLocal<Request> request = new ThreadLocal<>();
}
