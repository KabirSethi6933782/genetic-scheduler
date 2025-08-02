public class Course {
    private String name;
    private String professor;
    private int studentCount;
    private int duration;

    public Course(String name, String professor, int studentCount, int duration) {
        this.name = name;
        this.professor = professor;
        this.studentCount = studentCount;
        this.duration = duration;
    }

    public String getName() {
        return name;
    }

    public String getProfessor() {
        return professor;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public int getDuration() {
        return duration;
    }
}

