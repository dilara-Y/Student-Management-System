import java.util.*;

/**
 * Abstract Base Class implements Reportable İnterface
 */
public abstract class Person implements Reportable  {
    protected String id;
    protected String name;
    protected String email;
    protected String department;

    public Person(String id, String name, String email, String department) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }

    public abstract String getType();
}
/**
 * Academic Member Subclass
 */
class AcademicMember extends Person {
    private Set<Course> taughtCourses = new HashSet<>();
    private boolean isDepartmentHead = false;

    public AcademicMember(String id, String name, String email, String department) {
        super(id, name, email, department);
    }

    @Override
    public String getType() {
        return "Academic Member";
    }

    public void assignCourse(Course course) {
        taughtCourses.add(course);
    }

    public Set<Course> getTaughtCourses() {
        return new HashSet<>(taughtCourses);
    }

    public void setDepartmentHead(boolean isHead) {
        this.isDepartmentHead = isHead;
    }

    public boolean isDepartmentHead() {
        return isDepartmentHead;
    }

    /**
     * Using interface for generating reports in the StudentManagementSystem.java
     * @return
     */
    @Override
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("Faculty ID: ").append(id).append("\n");
        report.append("Name: ").append(name).append("\n");
        report.append("Email: ").append(email).append("\n");
        report.append("Department: ").append(department).append("\n");
        return report.toString();
    }
}

/**
 * Student Subclass
 * Enrolling and completing courses
 * calculating GPA
 */
class Student extends Person {
    private Set<Course> enrolledCourses = new LinkedHashSet<>();
    private Map<Course, String> completedCourses = new LinkedHashMap<>();

    public Student(String id, String name, String email, String department) {
        super(id, name, email, department);
    }

    @Override
    public String getType() {
        return "Student";
    }

    public void enrollCourse(Course course) {
        enrolledCourses.add(course);
    }

    public void completeCourse(Course course, String grade) {
        if (enrolledCourses.contains(course)) {
            enrolledCourses.remove(course);
        }
        completedCourses.put(course, grade);
    }

    public Set<Course> getEnrolledCourses() {
        return new LinkedHashSet<>(enrolledCourses);
    }

    public Map<Course, String> getCompletedCourses() {
        return new LinkedHashMap<>(completedCourses);
    }

    public double calculateGPA() {
        if (completedCourses.isEmpty()) return 0.0;

        double totalPoints = 0;
        int totalCredits = 0;

        for (Map.Entry<Course, String> entry : completedCourses.entrySet()) {
            Course course = entry.getKey();
            String grade = entry.getValue();
            double gradeValue = GradeConverter.getGradeValue(grade);

            totalPoints += gradeValue * course.getCredits();
            totalCredits += course.getCredits();
        }

        return totalCredits > 0 ? totalPoints / totalCredits : 0.0;
    }
    /**
     * Using interface for generating reports in the StudentManagementSystem.java
     * @return
     */
    @Override
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("Student ID: ").append(id).append("\n");
        report.append("Name: ").append(name).append("\n");
        report.append("Email: ").append(email).append("\n");
        report.append("Major: ").append(department).append("\n");
        report.append("Status: Active\n");
        return report.toString();
    }

    /**
     * For details another report method
     * @return report information
     */
    public String generateDetailedReport() {
        StringBuilder report = new StringBuilder(generateReport()).append("\n");

        report.append("\nEnrolled Courses:\n");
        if (enrolledCourses.isEmpty()) {
            report.append("-\n");
        } else {
            for (Course course : enrolledCourses) {
                report.append("- ").append(course.getName())
                        .append(" (").append(course.getCode()).append(")\n");
            }
        }

        report.append("\nCompleted Courses:\n");
        if (completedCourses.isEmpty()) {
            report.append("-\n");
        } else {
            for (Map.Entry<Course, String> entry : completedCourses.entrySet()) {
                report.append("- ").append(entry.getKey().getName())
                        .append(" (").append(entry.getKey().getCode())
                        .append("): ").append(entry.getValue()).append("\n");
            }
        }

        report.append(String.format(Locale.US,"\nGPA: %.2f\n", calculateGPA()));
        return report.toString();
    }


}

