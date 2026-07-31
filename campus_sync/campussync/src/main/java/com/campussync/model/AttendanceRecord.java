package com.campussync.model;

import java.util.Date;

// ─── Attendance record ───────────────────────────────────────
public class AttendanceRecord {
    private int    attId;
    private int    studentId;
    private String studentName;
    private String regNumber;
    private int    subjectId;
    private String subjectCode;
    private String subjectName;
    private int    facultyId;
    private String attDate;
    private int    periodNo;
    private String status;  // P / A / OD / LATE

    public int    getAttId()           { return attId; }
    public void   setAttId(int v)      { attId = v; }
    public int    getStudentId()       { return studentId; }
    public void   setStudentId(int v)  { studentId = v; }
    public String getStudentName()           { return studentName; }
    public void   setStudentName(String v)   { studentName = v; }
    public String getRegNumber()             { return regNumber; }
    public void   setRegNumber(String v)     { regNumber = v; }
    public int    getSubjectId()       { return subjectId; }
    public void   setSubjectId(int v)  { subjectId = v; }
    public String getSubjectCode()           { return subjectCode; }
    public void   setSubjectCode(String v)   { subjectCode = v; }
    public String getSubjectName()           { return subjectName; }
    public void   setSubjectName(String v)   { subjectName = v; }
    public int    getFacultyId()       { return facultyId; }
    public void   setFacultyId(int v)  { facultyId = v; }
    public String getAttDate()               { return attDate; }
    public void   setAttDate(String v)       { attDate = v; }
    public int    getPeriodNo()        { return periodNo; }
    public void   setPeriodNo(int v)   { periodNo = v; }
    public String getStatus()                { return status; }
    public void   setStatus(String v)        { status = v; }
}
