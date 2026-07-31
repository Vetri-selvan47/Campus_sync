package com.campussync.model;

public class Announcement {
    private int    annId;
    private int    facultyId;
    private String facultyName;
    private String title;
    private String body;
    private String category;       // info | urgent | success | warning
    private String targetSection;
    private String createdAt;

    public int    getAnnId()               { return annId; }
    public void   setAnnId(int v)          { annId = v; }
    public int    getFacultyId()           { return facultyId; }
    public void   setFacultyId(int v)      { facultyId = v; }
    public String getFacultyName()               { return facultyName; }
    public void   setFacultyName(String v)       { facultyName = v; }
    public String getTitle()                     { return title; }
    public void   setTitle(String v)             { title = v; }
    public String getBody()                      { return body; }
    public void   setBody(String v)              { body = v; }
    public String getCategory()                  { return category; }
    public void   setCategory(String v)          { category = v; }
    public String getTargetSection()             { return targetSection; }
    public void   setTargetSection(String v)     { targetSection = v; }
    public String getCreatedAt()                 { return createdAt; }
    public void   setCreatedAt(String v)         { createdAt = v; }
}
