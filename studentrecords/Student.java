package studentrecords;

public class Student {
    private final String id;
    private String name;
    private String department;
    private int semester;
    private double gpa;

    public Student(String id, String name, String department, int semester, double gpa) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Student ID cannot be blank.");
        }
        this.id = id.trim().toUpperCase();
        updateDetails(name, department, semester, gpa);
    }

    public final void updateDetails(String name, String department, int semester, double gpa) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be blank.");
        }
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be blank.");
        }
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester must be between 1 and 8.");
        }
        if (gpa < 0.0 || gpa > 10.0) {
            throw new IllegalArgumentException("GPA must be between 0.0 and 10.0.");
        }
        this.name = name.trim();
        this.department = department.trim();
        this.semester = semester;
        this.gpa = gpa;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public double getGpa() {
        return gpa;
    }

    public String getGrade() {
        if (gpa >= 9.0) return "O";
        if (gpa >= 8.0) return "A+";
        if (gpa >= 7.0) return "A";
        if (gpa >= 6.0) return "B+";
        if (gpa >= 5.0) return "B";
        return "C";
    }

    @Override
    public String toString() {
        return String.format("%s | %s (%s, Sem %d) - GPA: %.2f [%s]",
                id, name, department, semester, gpa, getGrade());
    }
}