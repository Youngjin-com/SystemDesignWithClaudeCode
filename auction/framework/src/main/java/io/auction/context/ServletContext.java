package io.auction.context;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class ServletContext {

    public static boolean hasHttpServletRequest() {
        //
        try {
            ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            return true;
        } catch (NullPointerException e) {
            return false;
        }
    }

    public static HttpServletRequest getHttpServletRequest() {
        //
        return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
    }

}
