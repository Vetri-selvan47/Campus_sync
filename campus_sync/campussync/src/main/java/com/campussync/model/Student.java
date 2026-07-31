package com.campussync.model;

public class Student {
    private int    studentId;
    private String regNumber;
    private String name;
    private String fatherName;
    private String email;
    private String phone;
    private String section;
    private int    year;
    private String batch;
    private int    deptId;
    private String deptName;
    private double cgpa;
    private boolean isActive;
    // computed
    private int    totalClasses;
    private int    presentCount;
    private double attendancePct;

    public Student() {}

    // ── Getters & Setters ──
    public int     getStudentId()     { return studentId; }
    public void    setStudentId(int v){ studentId = v; }

    public String  getRegNumber()       { return regNumber; }
    public void    setRegNumber(String v){ regNumber = v; }

    public String  getName()       { return name; }
    public void    setName(String v){ name = v; }

    public String  getFatherName()       { return fatherName; }
    public void    setFatherName(String v){ fatherName = v; }

    public String  getEmail()       { return email; }
    public void    setEmail(String v){ email = v; }

    public String  getPhone()       { return phone; }
    public void    setPhone(String v){ phone = v; }

    public String  getSection()       { return section; }
    public void    setSection(String v){ section = v; }

    public int     getYear()       { return year; }
    public void    setYear(int v)  { year = v; }

    public String  getBatch()       { return batch; }
    public void    setBatch(String v){ batch = v; }

    public int     getDeptId()     { return deptId; }
    public void    setDeptId(int v){ deptId = v; }

    public String  getDeptName()       { return deptName; }
    public void    setDeptName(String v){ deptName = v; }

    public double  getCgpa()       { return cgpa; }
    public void    setCgpa(double v){ cgpa = v; }

    public boolean isActive()        { return isActive; }
    public void    setActive(boolean v){ isActive = v; }

    public int     getTotalClasses()     { return totalClasses; }
    public void    setTotalClasses(int v){ totalClasses = v; }

    public int     getPresentCount()     { return presentCount; }
    public void    setPresentCount(int v){ presentCount = v; }

    public double  getAttendancePct()     { return attendancePct; }
    public void    setAttendancePct(double v){ attendancePct = v; }
}
