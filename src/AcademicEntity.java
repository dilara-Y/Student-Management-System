import java.util.*;

/**
 * Abstract Base Class For Academic Entities implements Reportable Interface
 */

public abstract class AcademicEntity implements Reportable {
    protected String code;
    protected String name;
    protected String description;

    public AcademicEntity(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }

    public abstract String getType();
}

/**
 * Subclass of AcademicEntity
 * For generating reports implements Reportable
 */
class Department extends AcademicEntity {
    private AcademicMember head;

    public Department(String code, String name, String description) {
        super(code, name, description);
    }

    @Override
    public String getType() {
        return "Department";
    }

    public void setHead(AcademicMember head) {
        this.head = head;
    }

    public AcademicMember getHead() {
        return head;
    }
    @Override
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("Department Code: ").append(code).append("\n");
        report.append("Name: ").append(name).append("\n");
        if (head != null) {
            report.append("Head: ").append(head.getName()).append("\n\n");
        } else {
            report.append("Head: Not assigned\n\n");
        }

        report.append("----------------------------------------\n");
        return report.toString();
    }
}


/**
 * Subclass of AcademicEntity
 * For generating reports implements Reportable
 */

class Program extends AcademicEntity {
    private Department department;
    private String degreeLevel;
    private int totalCredits;
    private List<Course> courses;

    public Program(String code, String name, String description,
                   Department department, String degreeLevel, int totalCredits) {
        super(code, name, description);
        this.department = department;
        this.degreeLevel = degreeLevel;
        this.totalCredits = totalCredits;
        this.courses = new ArrayList<>();
    }

    @Override
    public String getType() {
        return "Program";
    }

    public void addCourse(Course course) {
        courses.add(course);
    }

    public List<Course> getCourses() {
        return courses;
    }

    public Department getDepartment() { return department; }
    public String getDegreeLevel() { return degreeLevel; }
    public int getTotalCredits() { return totalCredits; }

    @Override
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("Program Code: ").append(code).append("\n");
        report.append("Name: ").append(name).append("\n");
        report.append("Department: ").append(department.getName()).append("\n");
        report.append("Degree Level: ").append(degreeLevel).append("\n");
        report.append("Required Credits: ").append(totalCredits).append("\n");

        if (!courses.isEmpty()) {
            StringBuilder sb = new StringBuilder("{");
            for (int i = 0; i < courses.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(courses.get(i).getCode());
            }
            sb.append("}");
            report.append("Courses: ").append(sb.toString()).append("\n");
        } else {
            report.append("Courses: -\n");
        }
        return report.toString();
    }

}
/**
 * Subclass of AcademicEntity
 * For generating reports implements Reportable
 */
class Course extends AcademicEntity {
    private Department department;
    private int credits;
    private String semester;
    private Program program;
    private AcademicMember instructor;
    private Set<Student> enrolledStudents;
    private Map<Student, String> studentGrades;

    public Course(String code, String name, String description,
                  Department department, int credits, String semester) {
        super(code, name, description);
        this.department = department;
        this.credits = credits;
        this.semester = semester;
        this.enrolledStudents = new HashSet<>();
        this.studentGrades = new HashMap<>();
    }

    @Override
    public String getType() {
        return "Course";
    }

    public void setProgram(Program program) {
        this.program = program;
    }

    public void setInstructor(AcademicMember instructor) {
        this.instructor = instructor;
    }

    public void enrollStudent(Student student) {
        enrolledStudents.add(student);
    }
    /**
     * Grades of students which are enrolled to courses
     */
    public void assignGrade(Student student, String grade) {
        if (enrolledStudents.contains(student)) {
            studentGrades.put(student, grade);
        }
    }

    public double calculateAverageGrade() {
        if (studentGrades.isEmpty()) return 0.0;

        double sum = 0;
        for (String grade : studentGrades.values()) {
            sum += GradeConverter.getGradeValue(grade);
        }
        return sum / studentGrades.size();
    }

    public Map<String, Integer> getGradeDistribution() {
        Map<String, Integer> distribution = new HashMap<>();
        for (String grade : studentGrades.values()) {
            distribution.put(grade, distribution.getOrDefault(grade, 0) + 1);
        }
        return distribution;
    }

    // Getters
    public Department getDepartment() { return department; }
    public int getCredits() { return credits; }
    public String getSemester() { return semester; }
    public Program getProgram() { return program; }
    public AcademicMember getInstructor() { return instructor; }
    public Set<Student> getEnrolledStudents() { return new HashSet<>(enrolledStudents); }

    @Override
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("Course Code: ").append(code).append("\n");
        report.append("Name: ").append(name).append("\n");
        report.append("Department: ").append(department.getName()).append("\n");
        report.append("Credits: ").append(credits).append("\n");
        report.append("Semester: ").append(semester).append("\n");
        return report.toString();
    }

    public String generateDetailedReport() {
        StringBuilder report = new StringBuilder(generateReport()).append("\n");

        if (instructor != null) {
            report.append("Instructor: ").append(instructor.getName()).append("\n");
        } else {
            report.append("Instructor: Not assigned\n");
        }

        report.append("\nEnrolled Students:\n");
        List<Student> sortedStudents = new ArrayList<>(enrolledStudents);
        Collections.sort(sortedStudents, Comparator.comparing(Student::getId));
        for (Student student : sortedStudents) {
            report.append("- ").append(student.getName())
                    .append(" (ID: ").append(student.getId()).append(")\n");
        }
        /**
         * Course Reports İnformations
         */
        Map<String, Integer> gradeDist = getGradeDistribution();
        if (!gradeDist.isEmpty()) {
            report.append("\nGrade Distribution:\n");
            List<String> sortedGrades = new ArrayList<>(gradeDist.keySet());
            Collections.sort(sortedGrades);
            for (String grade : sortedGrades) {
                report.append(grade).append(": ").append(gradeDist.get(grade)).append("\n");
            }
            report.append(String.format("\nAverage Grade: %.2f\n\n", calculateAverageGrade()));
        } else {
            report.append("\nGrade Distribution:\n");
            report.append("\nAverage Grade: 0.00\n\n");
        }
        return report.toString();
    }
}