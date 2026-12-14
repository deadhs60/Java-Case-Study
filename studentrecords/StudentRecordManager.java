package studentrecords;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class StudentRecordManager {
    private final List<Student> records = new ArrayList<>();

    public StudentRecordManager() {
        seedSampleStudents();
    }

    private void seedSampleStudents() {
        records.add(new Student("STU101", "Aarav Sharma", "CSE", 3, 8.75));
        records.add(new Student("STU102", "Priya Nair", "ECE", 4, 9.10));
        records.add(new Student("STU103", "Rohan Verma", "CSE", 3, 7.80));
        records.add(new Student("STU104", "Ananya Rao", "ISE", 5, 8.45));
        records.add(new Student("STU105", "Vikram Joshi", "ME", 2, 7.25));
    }

    public boolean addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student object cannot be null.");
        }
        if (findById(student.getId()) != null) {
            return false;
        }
        records.add(student);
        return true;
    }

    public boolean updateStudent(String id, String name, String department, int semester, double gpa) {
        Student existing = findById(id);
        if (existing == null) {
            return false;
        }
        existing.updateDetails(name, department, semester, gpa);
        return true;
    }

    public boolean deleteStudent(String id) {
        Student existing = findById(id);
        if (existing == null) {
            return false;
        }
        return records.remove(existing);
    }

    public Student findById(String id) {
        if (id == null) {
            return null;
        }
        String target = id.trim().toUpperCase(Locale.ROOT);
        for (Student s : records) {
            if (s.getId().equalsIgnoreCase(target)) {
                return s;
            }
        }
        return null;
    }

    public List<Student> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return Collections.unmodifiableList(records);
        }
        String q = keyword.trim().toLowerCase(Locale.ROOT);
        List<Student> matches = new ArrayList<>();
        for (Student s : records) {
            if (s.getId().toLowerCase(Locale.ROOT).contains(q)
                    || s.getName().toLowerCase(Locale.ROOT).contains(q)
                    || s.getDepartment().toLowerCase(Locale.ROOT).contains(q)
                    || String.valueOf(s.getSemester()).equals(q)) {
                matches.add(s);
            }
        }
        return matches;
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(records);
    }

    public int getTotalCount() {
        return records.size();
    }

    public double getAverageGpa() {
        if (records.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (Student s : records) {
            sum += s.getGpa();
        }
        return sum / records.size();
    }
}