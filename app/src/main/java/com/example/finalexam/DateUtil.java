package com.example.finalexam;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
public class DateUtil {
    public static String today() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return format.format(new Date());
    }
    public static String formatDate(Date date) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return format.format(date);
    }
    public static String toDisplay(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) {
            return "";
        }
        try {
            SimpleDateFormat from = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            SimpleDateFormat to = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
            Date date = from.parse(isoDate);
            return to.format(date);
        } catch (Exception e) {
            return isoDate;
        }
    }
    public static Calendar toCalendar(String isoDate) {
        Calendar calendar = Calendar.getInstance();
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date date = format.parse(isoDate);
            if (date != null) {
                calendar.setTime(date);
            }
        } catch (Exception e) {
        }
        return calendar;
    }
    public static boolean isInRange(String date, String start, String end) {
        if (date == null) {
            return false;
        }
        if (start != null && date.compareTo(start) < 0) {
            return false;
        }
        if (end != null && date.compareTo(end) > 0) {
            return false;
        }
        return true;
    }
}
