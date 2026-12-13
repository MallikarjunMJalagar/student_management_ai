# Student Management System (SMS) - Android, Java OOP Lab Project

## 1. How to build and run
1. Install **Android Studio** (Hedgehog or newer) with JDK 17 (bundled).
2. Unzip the project, then **File > Open** and select the `StudentManagementSystem` folder.
3. Let Gradle sync (internet needed once: it downloads AndroidX, Material and MPAndroidChart from JitPack). If Android Studio asks to create/upgrade the Gradle wrapper, accept.
4. Start an emulator (API 24+) or plug in a phone with USB debugging.
5. Press **Run**. To get an APK: **Build > Build Bundle(s)/APK(s) > Build APK(s)**.

**Demo login:** username `admin`, password `admin123` (plain text on purpose - local college demo only).
The database is created on first launch with 10 students, 4 courses, 10 days of attendance and marks. Data persists after closing the app. To reset: uninstall the app or clear its storage.

## 2. Architecture
UI (activities + XML) -> Adapters -> DAOs (database/) -> SQLite. Business rules live in models (validating setters) and utils (`Validator`, `GradeCalculator`).

```
com.example.studentmanagementsystem
  activities/  Splash, Login, Main(Dashboard), StudentList, AddStudent, EditStudent, StudentDetails,
               Academics, Attendance, Marks, Course, Reports, Profile, BaseActivity
  adapters/    StudentAdapter, CourseAdapter, AttendanceAdapter, MarksAdapter
  models/      Person(abstract), Student, Admin, Course, AttendanceRecord, MarksRecord
  database/    DatabaseHelper, StudentDAO, CourseDAO, AttendanceDAO, MarksDAO, AdminDAO
  interfaces/  Manageable<T>, Gradable
  utils/       Validator, GradeCalculator, DateUtils, SessionManager, ChartHelper, Constants
```

**Screen flow:** Splash -> Login -> Dashboard. Bottom navigation: Home | Students | Academics | Reports | Profile.
Students -> (+) Add Student, or tap a student -> Details -> Edit / Delete. Academics -> Attendance, Marks, Courses. Profile -> Logout.

## 3. Database
| Table | Columns / keys |
|---|---|
| Admin | id PK, username UNIQUE, password, full_name, email, phone, dob |
| Students | id PK, name, **usn UNIQUE**, email, phone, department, semester, section, dob |
| Courses | id PK, code UNIQUE, name, credits, department |
| StudentCourses | (student_id FK, course_id FK) composite PK - links students to courses |
| Attendance | id PK, student_id FK, date, status, UNIQUE(student_id, date) |
| Marks | id PK, student_id FK, course_id FK, marks_obtained, max_marks, UNIQUE(student_id, course_id) |

Foreign keys use `ON DELETE CASCADE` (enabled in `onConfigure`), so deleting a student removes their attendance, marks and enrollments.

## 4. Grade scale
A+ >= 90, A >= 80, B >= 70, C >= 60, D >= 50, E >= 40, F below 40.
Attendance % = present days / total days x 100. Student performance % = total marks obtained / total maximum marks x 100.

## 5. The four OOP pillars (with real code from this project)

### Encapsulation - `models/Person.java`, `Student.java`
Fields are `private`; they can only be changed through setters that validate.
```java
private String phone;
public void setPhone(String phone) {
    if (!Validator.isValidPhone(phone)) throw new IllegalArgumentException("Phone must be exactly 10 digits");
    this.phone = phone.trim();
}
public String getPhone() { return phone; }
```
Used when saving a student: `AddStudentActivity.save()` calls the setters inside try/catch and shows the message.

### Inheritance - `Student extends Person`, `Admin extends Person`
```java
public class Student extends Person {
    public Student(String name, String usn, String email, String phone, String department, int semester, String section, String dob) {
        super(name, email, phone, dob);   // name/email/phone/dob code is reused from Person
        setUsn(usn); ...
```
`EditStudentActivity extends AddStudentActivity` is a second example: the edit screen reuses the whole add form.

### Polymorphism
*Compile-time (overloading):* `GradeCalculator.percentage(double, double)` and `percentage(ArrayList<MarksRecord>)`; `MarksRecord.calculatePercentage()` and `calculatePercentage(double, double)`; `Person` has two constructors.

*Runtime (overriding):* `Person` declares `abstract String getRole()` and `getDisplayInfo()`. `Student` returns `"Student"` and the USN/department line; `Admin` returns `"Administrator"` and the username/email line. The same code works for both:
```java
protected void bindPerson(Person p, TextView avatar, TextView name, TextView role, TextView info) {
    role.setText(p.getRole());          // Student's or Admin's version runs, decided at runtime
    info.setText(p.getDisplayInfo());
}
```
Also `EditStudentActivity` overrides `isEditMode()` and `getStudentId()`.

### Abstraction
* `abstract class Person` - cannot be instantiated; forces subclasses to implement `getRole()` and `getDisplayInfo()`.
* `interface Manageable<T>` - `add, update, delete, getAll, getById`, implemented by all five DAOs. Activities do not write SQL; they call these methods.
* `interface Gradable` - implemented by `MarksRecord`.

### Other concepts
Constructors (empty and full), `ArrayList` everywhere, `LinkedHashMap` for chart data, try/catch (`IllegalArgumentException`, `NumberFormatException`, `SQLiteException`), access modifiers (`private` fields, `protected getInitials()` and `isEditMode()`, `public` API, package-private ViewHolders), `static` utility classes with private constructors, singleton (`DatabaseHelper.getInstance`), interfaces as callbacks (adapter listeners).

## 6. Viva questions and answers
1. **What is encapsulation here?** Model fields are private; getters/setters expose them and setters validate (phone 10 digits, valid email, semester 1-8).
2. **Why does `Person` use `abstract`?** A generic "person" has no meaning on its own; it only holds shared data and forces subclasses to define `getRole()`/`getDisplayInfo()`.
3. **Abstract class vs interface?** Abstract class: shared state + code, single inheritance (`Person`). Interface: pure contract, a class can implement many (`Manageable`, `Gradable`).
4. **Show inheritance.** `Student` and `Admin` extend `Person` and call `super(...)`, reusing name/email/phone/dob and validation.
5. **Method overloading example?** `GradeCalculator.percentage(double,double)` vs `percentage(ArrayList<MarksRecord>)`.
6. **Method overriding example?** `getRole()` in `Student` and `Admin`; `toString()` in `Student`/`Course`; `isEditMode()` in `EditStudentActivity`.
7. **What is runtime polymorphism and where is it used?** The JVM picks the method by the real object type. `bindPerson(Person p, ...)` is called with a `Student` on the details screen and an `Admin` on the profile screen.
8. **Why a `Manageable<T>` interface?** One contract for all DAOs; the UI depends on the abstraction, not on SQL details. Generics make it reusable for any model.
9. **What does `super` do?** Calls the parent constructor/method (`super(name, email, phone, dob)`).
10. **Why are some constructors empty?** `StudentDAO` creates an empty `Student` and fills it from a database row with setters.
11. **How is the USN kept unique?** SQL `UNIQUE` constraint plus `StudentDAO.isUsnTaken()` check before saving, so the user sees a friendly error.
12. **How does exception handling help?** Setters throw `IllegalArgumentException`; activities catch it and show a Toast, so bad input never crashes the app.
13. **What is a DAO?** Data Access Object: a class holding all SQL for one table, separating database code from UI code.
14. **What is `SQLiteOpenHelper`?** Android class that creates/opens the database and calls `onCreate`/`onUpgrade`.
15. **What is a foreign key / cascade?** `Attendance.student_id` references `Students.id`; `ON DELETE CASCADE` removes the child rows when a student is deleted.
16. **Why is `DatabaseHelper` a singleton?** One shared database connection avoids locking problems.
17. **What is `ArrayList` used for?** Holding lists of students/courses/records returned from queries and shown in RecyclerView/spinners.
18. **What does the access modifier `protected` do?** Visible in the same package and to subclasses; `Person.getInitials()` is protected.
19. **What is a RecyclerView adapter?** Connects a list of objects to row views and reuses views for efficiency (`StudentAdapter`).
20. **How is attendance % calculated?** Present days divided by total recorded days, times 100 (`AttendanceDAO.getPercentage`).
21. **Why `static` in `Validator`?** It needs no object state, so it is called as `Validator.isValidEmail(...)`; its constructor is private.
22. **How does data persist?** SQLite writes to a file in the app's private storage, so records remain after the app closes.
