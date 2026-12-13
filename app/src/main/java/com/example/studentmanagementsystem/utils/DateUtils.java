package com.example.studentmanagementsystem.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Dates are stored in the database as text: yyyy-MM-dd. */
public class DateUtils {
    private static final SimpleDateFormat FMT = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private DateUtils() { }

    public static String today() { return FMT.format(new Date()); }

    public static String daysAgo(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -days);
        return FMT.format(c.getTime());
    }

    /** Turns date-picker values (month is 0-based) into yyyy-MM-dd. */
    public static String format(int year, int month0, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month0 + 1, day);
    }
}
