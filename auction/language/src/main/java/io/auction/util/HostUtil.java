package io.auction.util;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class HostUtil {

    /**
     * 호스트 이름을 얻는다.
     * @return
     */
    public static String getHostName() {
        //
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return StringUtil.empty();
        }
    }
}
