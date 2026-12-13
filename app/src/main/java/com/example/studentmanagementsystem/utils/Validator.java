package com.example.studentmanagementsystem.utils;

import java.util.regex.Pattern;

/** Central place for input validation rules. */
public class Validator {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9]{10}$");
    private static final Pattern USN   = Pattern.compile("^[A-Za-z0-9]{6,15}$");
    private static final Pattern DATE  = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    private Validator() { }  // utility class: no objects needed

    public static boolean isEmpty(String s)        { return s == null || s.trim().isEmpty(); }
    public static boolean isValidEmail(String s)   { return !isEmpty(s) && EMAIL.matcher(s.trim()).matches(); }
    public static boolean isValidPhone(String s)   { return !isEmpty(s) && PHONE.matcher(s.trim()).matches(); }
    public static boolean isValidUsn(String s)     { return !isEmpty(s) && USN.matcher(s.trim()).matches(); }
    public static boolean isValidDate(String s)    { return !isEmpty(s) && DATE.matcher(s.trim()).matches(); }
    public static boolean isValidSemester(int sem) { return sem >= 1 && sem <= 8; }
}
