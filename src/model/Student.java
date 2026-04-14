package model;

public class Student {

    private int student_id;
    private String name;
    private String phone_no;
    private String email;
    private Integer room_id;
    private String college;
    private int year;
    private String department;

    //Constructor for fetching (without student id)
    public Student(String name,String phone_no,String email,Integer room_id,String college,int year,String department ) {

        this.name = name;
        this.phone_no = phone_no;
        this.email = email;
        this.room_id = room_id;
        this.college = college;
        this.year = year;
        this.department = department;

    }
    // Constructor for fetching (with student id)
    public Student(int student_id,String name,String phone_no,String email,Integer room_id,String college,int year,String department ) {

        this.student_id = student_id;
        this.name = name;
        this.phone_no = phone_no;
        this.email = email;
        this.room_id = room_id;
        this.college = college;
        this.year = year;
        this.department = department;

    }

    // Optional convenience constructor (without year)
    public Student(String name, String phone_no, String email, Integer room_id, String college, String department) {
        this(name, phone_no, email, room_id, college, 0, department);
    }

    // Getters
    public int getStudentId() { return student_id; }
    public String getName() { return name; }
    public String getPhoneNo() { return phone_no; }
    public String getEmail() { return email; }
    public Integer getRoomId() { return room_id; }
    public String getCollege() { return college; }
    public int getYear() { return year; }
    public String getDepartment() { return department; }

    public void setStudentId(int student_id) { this.student_id = student_id; }
    public void setName(String name) { this.name = name; }
    public void setPhoneNo(String phone_no) { this.phone_no = phone_no; }
    public void setEmail(String email) { this.email = email; }
    public void setRoomId(Integer room_id) { this.room_id = room_id; }
    public void setCollege(String college) { this.college = college; }
    public void setYear(int year) { this.year = year; }
    public void setDepartment(String department) { this.department = department; }

}
