package com.example.studentmanagementsystem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studentmanagementsystem.utils.DateUtils;

import java.util.Random;

/** Creates the SQLite database, its 6 tables, and inserts sample data on first run. */
public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "sms.db";
    public static final int DB_VERSION = 1;

    // Table names
    public static final String T_ADMIN = "Admin";
    public static final String T_STUDENTS = "Students";
    public static final String T_COURSES = "Courses";
    public static final String T_STUDENT_COURSES = "StudentCourses";
    public static final String T_ATTENDANCE = "Attendance";
    public static final String T_MARKS = "Marks";

    private static DatabaseHelper instance;

    /** Singleton: the whole app shares one helper. */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) instance = new DatabaseHelper(context.getApplicationContext());
        return instance;
    }

    private DatabaseHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);   // needed for ON DELETE CASCADE
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_ADMIN + " (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, password TEXT NOT NULL, full_name TEXT NOT NULL, "
                + "email TEXT NOT NULL, phone TEXT NOT NULL, dob TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + T_STUDENTS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, usn TEXT NOT NULL UNIQUE, email TEXT NOT NULL, phone TEXT NOT NULL, "
                + "department TEXT NOT NULL, semester INTEGER NOT NULL, section TEXT NOT NULL, dob TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + T_COURSES + " (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "code TEXT NOT NULL UNIQUE, name TEXT NOT NULL, credits INTEGER NOT NULL, department TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + T_STUDENT_COURSES + " ("
                + "student_id INTEGER NOT NULL, course_id INTEGER NOT NULL, "
                + "PRIMARY KEY (student_id, course_id), "
                + "FOREIGN KEY (student_id) REFERENCES " + T_STUDENTS + "(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (course_id) REFERENCES " + T_COURSES + "(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + T_ATTENDANCE + " (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "student_id INTEGER NOT NULL, date TEXT NOT NULL, status TEXT NOT NULL, "
                + "UNIQUE (student_id, date), "
                + "FOREIGN KEY (student_id) REFERENCES " + T_STUDENTS + "(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + T_MARKS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "student_id INTEGER NOT NULL, course_id INTEGER NOT NULL, "
                + "marks_obtained REAL NOT NULL, max_marks REAL NOT NULL, "
                + "UNIQUE (student_id, course_id), "
                + "FOREIGN KEY (student_id) REFERENCES " + T_STUDENTS + "(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (course_id) REFERENCES " + T_COURSES + "(id) ON DELETE CASCADE)");

        insertSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + T_MARKS);
        db.execSQL("DROP TABLE IF EXISTS " + T_ATTENDANCE);
        db.execSQL("DROP TABLE IF EXISTS " + T_STUDENT_COURSES);
        db.execSQL("DROP TABLE IF EXISTS " + T_COURSES);
        db.execSQL("DROP TABLE IF EXISTS " + T_STUDENTS);
        db.execSQL("DROP TABLE IF EXISTS " + T_ADMIN);
        onCreate(db);
    }

    /** Demo admin (admin / admin123), 10 students, 4 courses, attendance and marks. */
    private void insertSampleData(SQLiteDatabase db) {
        ContentValues a = new ContentValues();
        a.put("username", "admin");
        a.put("password", "admin123");
        a.put("full_name", "Admin User");
        a.put("email", "admin@college.edu");
        a.put("phone", "9000000001");
        a.put("dob", "1985-05-15");
        db.insert(T_ADMIN, null, a);

        String[][] courses = {
                {"CS201", "Data Structures", "4", "CSE"}, {"CS202", "OOP with Java", "4", "CSE"},
                {"CS203", "Database Systems", "3", "CSE"}, {"MA201", "Discrete Mathematics", "3", "Mathematics"}};
        for (String[] c : courses) {
            ContentValues v = new ContentValues();
            v.put("code", c[0]); v.put("name", c[1]);
            v.put("credits", Integer.parseInt(c[2])); v.put("department", c[3]);
            db.insert(T_COURSES, null, v);
        }

        // name, usn, department, semester, section, dob
        String[][] students = {
                {"Aarav Sharma", "1AB22CS001", "CSE", "3", "A", "2004-03-12"},
                {"Diya Nair", "1AB22CS002", "CSE", "3", "A", "2004-07-21"},
                {"Rohan Gupta", "1AB22CS003", "CSE", "3", "B", "2003-11-02"},
                {"Sneha Reddy", "1AB22IS004", "ISE", "3", "A", "2004-01-30"},
                {"Karan Mehta", "1AB22IS005", "ISE", "3", "B", "2004-09-18"},
                {"Ananya Iyer", "1AB22EC006", "ECE", "3", "A", "2004-05-09"},
                {"Vikram Singh", "1AB22EC007", "ECE", "3", "B", "2003-12-25"},
                {"Meera Joshi", "1AB22ME008", "MECH", "3", "A", "2004-02-14"},
                {"Arjun Rao", "1AB21CS009", "CSE", "5", "A", "2003-08-08"},
                {"Pooja Hegde", "1AB21IS010", "ISE", "5", "A", "2003-10-19"}};

        Random rnd = new Random(42);   // fixed seed: same sample data every install
        for (int i = 0; i < students.length; i++) {
            String[] s = students[i];
            ContentValues v = new ContentValues();
            v.put("name", s[0]);
            v.put("usn", s[1]);
            v.put("email", s[0].split(" ")[0].toLowerCase() + "@college.edu");
            v.put("phone", "98765432" + (10 + i));
            v.put("department", s[2]);
            v.put("semester", Integer.parseInt(s[3]));
            v.put("section", s[4]);
            v.put("dob", s[5]);
            long studentId = db.insert(T_STUDENTS, null, v);

            for (long courseId = 1; courseId <= 4; courseId++) {
                ContentValues sc = new ContentValues();
                sc.put("student_id", studentId); sc.put("course_id", courseId);
                db.insert(T_STUDENT_COURSES, null, sc);

                ContentValues m = new ContentValues();
                m.put("student_id", studentId); m.put("course_id", courseId);
                m.put("marks_obtained", 45 + rnd.nextInt(51));   // 45 to 95
                m.put("max_marks", 100);
                db.insert(T_MARKS, null, m);
            }
            for (int d = 1; d <= 10; d++) {
                ContentValues at = new ContentValues();
                at.put("student_id", studentId);
                at.put("date", DateUtils.daysAgo(d));
                at.put("status", rnd.nextInt(100) < 80 ? "Present" : "Absent");
                db.insert(T_ATTENDANCE, null, at);
            }
        }
    }
}
