package ai.auction.language;

import com.github.f4b6a3.tsid.TsidFactory;

public class TsIdUtil {
    //
    public static String next() {
        //
        int node = 10;
        return TsidFactory.newInstance4096(node).create().toString();
    }
}
