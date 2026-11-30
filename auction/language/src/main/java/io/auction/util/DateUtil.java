package io.auction.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class DateUtil {
    //
    private static final Logger logger = LoggerFactory.getLogger(DateUtil.class);

    /**
     * 포맷을 가진 날짜를 밀리세컨드로 변환한다.
     * @param time
     * @param pattern
     * @return
     */
    public static long toMilliseconds(String time, String pattern) {
        //
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);

        try {
            return simpleDateFormat.parse(time).getTime();
        } catch (ParseException e) {
            logger.error("", e);
            return 0L;
        }
    }

    /**
     * 밀리세컨드를 포맷을 가진 문자열로 변환한다.
     * @param time
     * @param pattern
     * @return
     */
    public static String toFromattedString(long time, String pattern) {
        //
        Date date = new Date(time);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        return simpleDateFormat.format(date);
    }

    /**
     * 현재 시간에 분을 더한다.
     * @param minutes
     * @return
     */
    public static long addMinutes(int minutes) {
        //
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, minutes);
        return calendar.getTimeInMillis();
    }

    /**
     * time에 분을 더한다.
     * @param time
     * @param minutes
     * @return
     */
    public static long addMinutes(long time, int minutes) {
        //
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(time);
        calendar.add(Calendar.MINUTE, minutes);
        return calendar.getTimeInMillis();
    }
}
