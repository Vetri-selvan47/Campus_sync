package com.campussync.model;

public class LeaveRequest {
    private int    leaveId;
    private int    studentId;
    private String studentName;
    private String regNumber;
    private String section;
    private String leaveType;   // Leave | OD
    private String fromDate;
    private String toDate;
    private int    noOfDays;
    private String reason;
    private String supportingDoc;
    private String status;      // pending | approved | rejected
    private Integer reviewedBy;
    private String reviewedAt;
    private String appliedAt;

    public int    getLeaveId()             { return leaveId; }
    public void   setLeaveId(int v)        { leaveId = v; }
    public int    getStudentId()           { return studentId; }
    public void   setStudentId(int v)      { studentId = v; }
    public String getStudentName()               { return studentName; }
    public void   setStudentName(String v)       { studentName = v; }
    public String getRegNumber()                 { return regNumber; }
    public void   setRegNumber(String v)         { regNumber = v; }
    public String getSection()                   { return section; }
    public void   setSection(String v)           { section = v; }
    public String getLeaveType()                 { return leaveType; }
    public void   setLeaveType(String v)         { leaveType = v; }
    public String getFromDate()                  { return fromDate; }
    public void   setFromDate(String v)          { fromDate = v; }
    public String getToDate()                    { return toDate; }
    public void   setToDate(String v)            { toDate = v; }
    public int    getNoOfDays()            { return noOfDays; }
    public void   setNoOfDays(int v)       { noOfDays = v; }
    public String getReason()                    { return reason; }
    public void   setReason(String v)            { reason = v; }
    public String getSupportingDoc()             { return supportingDoc; }
    public void   setSupportingDoc(String v)     { supportingDoc = v; }
    public String getStatus()                    { return status; }
    public void   setStatus(String v)            { status = v; }
    public Integer getReviewedBy()               { return reviewedBy; }
    public void    setReviewedBy(Integer v)      { reviewedBy = v; }
    public String  getReviewedAt()               { return reviewedAt; }
    public void    setReviewedAt(String v)       { reviewedAt = v; }
    public String  getAppliedAt()                { return appliedAt; }
    public void    setAppliedAt(String v)        { appliedAt = v; }
}
