import java.io.FileReader;
import java.util.*;
import java.io.*;

/**
 * StudentManagementSystem.java for taking information and creating reports
 */

class StudentManagementSystem {
    private Map<String, Student> students = new LinkedHashMap<>();
    private Map<String, AcademicMember> academicMembers = new LinkedHashMap<>();
    private Map<String, Department> departments = new LinkedHashMap<>();
    private Map<String, Program> programs = new LinkedHashMap<>();
    private Map<String, Course> courses = new LinkedHashMap<>();


    public Student getStudent(String id) {
        return students.get(id);
    }

    public AcademicMember getAcademicMember(String id) {
        return academicMembers.get(id);
    }

    public Person getPerson(String id) {
        Person person = students.get(id);
        if (person == null) {
            person = academicMembers.get(id);
        }
        return person;
    }

    /**
     * @param filename from Main for inputs
     * @throws IOException for error handling
     */
    public void loadPersons(String filename) throws IOException {
        System.out.printf("Reading Person Information %n");
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",");

                    String type = parts[0].trim();
                    String id = parts[1].trim();
                    String name = parts[2].trim();
                    String email = parts[3].trim();
                    String department = parts[4].trim();

                    if (type.equals("S")) {
                        Student student = new Student(id, name, email, department);
                        students.put(id, student);
                    } else if (type.equals("F")) {
                        AcademicMember academicMember = new AcademicMember(id, name, email, department);
                        academicMembers.put(id, academicMember);
                    } else {
                        throw new InvalidPersonTypeException("Invalid Person Type");
                    }

                } catch (InvalidPersonTypeException e) {
                    System.out.println(e.getMessage());
                }

            }
        }
    }
    /**
     *Students grade informations and error handling
     */
    public void loadGrades(String filename) throws IOException {
        System.out.printf("Reading Grades %n");
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    if (parts.length < 3) continue;

                    String grade = parts[0].trim();
                    String studentId = parts[1].trim();
                    String courseCode = parts[2].trim();

                    if (!GradeConverter.isValidGrade(grade)) {
                        throw new InvalidGradeException("Invalid grade: " + grade);
                    }

                    Student student = students.get(studentId);
                    if (student == null) {
                        throw new PersonNotFoundException("Student Not Found with ID " + studentId);
                    }

                    Course course = courses.get(courseCode);
                    if (course == null) {
                        throw new CourseNotFoundException("Course " + courseCode + " Not Found");
                    }

                    student.completeCourse(course, grade);
                    course.assignGrade(student, grade);
                } catch (InvalidGradeException | PersonNotFoundException | CourseNotFoundException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }
    /**
     * Departments and departments head informations and error handling
     */
    public void loadDepartments(String filename) throws IOException {
        System.out.printf("Reading Departments %n");
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",");

                    String code = parts[0].trim();
                    String name = parts[1].trim();
                    String description = parts[2].trim();
                    String headId = parts[3].trim();

                    Department department = new Department(code, name, description);
                    departments.put(code, department);

                    if (!headId.isEmpty()) {
                        AcademicMember head = academicMembers.get(headId);
                        if (head != null) {
                            department.setHead(head);
                            head.setDepartmentHead(true);
                        } else {
                            throw new PersonNotFoundException("Academic Member Not Found with ID " + headId);
                        }
                    }
                } catch (PersonNotFoundException e) {
                    System.out.println(e.getMessage());
                }

            }
        }
    }
    /**
     *
     * Program informations and error handling
     */
    public void loadPrograms(String filename) throws IOException {
        System.out.printf("Reading Programs %n");
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",");

                    String code = parts[0].trim();
                    String name = parts[1].trim();
                    String description = parts[2].trim();
                    String departmentName = parts[3].trim();
                    String degreeLevel = parts[4].trim();
                    int totalCredits = Integer.parseInt(parts[5].trim());

                    Department department = departments.values().stream()
                            .filter(d -> d.getName().equalsIgnoreCase(departmentName))
                            .findFirst()
                            .orElse(null);

                    if (department == null) {
                        throw new DepartmentNotFoundException("Department " + departmentName + " Not Found");
                    }

                    Program program = new Program(code, name, description,
                            department, degreeLevel, totalCredits);
                    programs.put(code, program);
                } catch (DepartmentNotFoundException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }
    /**
     * Courses informations from files and error handling
     */
    public void loadCourses(String filename) throws IOException {
        System.out.printf("Reading Courses %n");
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",");

                    String code = parts[0].trim();
                    String name = parts[1].trim();
                    String departmentName = parts[2].trim();
                    int credits = Integer.parseInt(parts[3].trim());
                    String semester = parts[4].trim();
                    String programCode = parts.length > 5 ? parts[5].trim() : "";

                    Department department = departments.values().stream()
                            .filter(d -> d.getName().equalsIgnoreCase(departmentName))
                            .findFirst()
                            .orElse(null);

                    if (department == null) {
                        throw new DepartmentNotFoundException("Department " + departmentName + " Not Found");
                    }

                    Course course = new Course(code, name, "", department, credits, semester);
                    courses.put(code, course);

                    if (!programCode.isEmpty()) {
                        Program program = programs.get(programCode);
                        if (program != null) {
                            course.setProgram(program);
                            program.addCourse(course);
                        } else {
                            throw new ProgramNotFoundException("Program " + programCode + " Not Found");
                        }
                    }
                } catch (DepartmentNotFoundException | ProgramNotFoundException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }
    /**
     *Assignments information
     */
    public void loadAssignments(String filename) throws IOException {
        System.out.printf("Reading Course Assignments %n");
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    if (parts.length < 3) continue;

                    String type = parts[0].trim();
                    String id = parts[1].trim();
                    String courseCode = parts[2].trim();

                    Course course = courses.get(courseCode);
                    if (course == null) {
                        throw new CourseNotFoundException("Course " + courseCode + " Not Found");
                    }

                    if (type.equals("S")) {
                        Student student = students.get(id);
                        if (student == null) {
                            throw new PersonNotFoundException("Student Not Found with ID " + id);
                        }
                        student.enrollCourse(course);
                        course.enrollStudent(student);
                    } else if (type.equals("F")) {
                        AcademicMember faculty = academicMembers.get(id);
                        if (faculty == null) {
                            throw new PersonNotFoundException("Academic Member Not Found with ID " + id);
                        }
                        course.setInstructor(faculty);
                        faculty.assignCourse(course);
                    }
                } catch (PersonNotFoundException | CourseNotFoundException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }

    /**
     * For easy access from the main
     */
    public void generateAllReports() {
        generateAcademicMembersReport();
        generateStudentsReport();
        generateDepartmentsReport();
        generateProgramsReport();
        generateCoursesReport();
        generateCourseReports();
        generateStudentReports();
    }
    /**
     * Output format and sort by ID also using Reportable interface
     */
    private void generateAcademicMembersReport() {
        System.out.printf("----------------------------------------%n");
        System.out.printf("            Academic Members%n");
        System.out.printf("----------------------------------------%n");

        List<AcademicMember> sortedFaculty = new ArrayList<>(academicMembers.values());
        Collections.sort(sortedFaculty, Comparator.comparing(AcademicMember::getId));

        for (AcademicMember faculty : sortedFaculty) {
            System.out.print(faculty.generateReport());
            System.out.println();
        }
        System.out.printf("----------------------------------------\n\n");
    }

    private void generateStudentsReport() {
        System.out.printf("----------------------------------------%n");
        System.out.printf("                STUDENTS%n");
        System.out.printf("----------------------------------------%n");

        List<Student> sortedStudents = new ArrayList<>(students.values());
        Collections.sort(sortedStudents, Comparator.comparing(Student::getId));

        for (Student student : sortedStudents) {
            System.out.print(student.generateReport());
            System.out.println();
        }
        System.out.printf("----------------------------------------\n\n");
    }

    private void generateDepartmentsReport() {
        System.out.printf("---------------------------------------%n");
        System.out.printf("              DEPARTMENTS%n");
        System.out.printf("---------------------------------------%n");

        List<Department> sortedDepartments = new ArrayList<>(departments.values());
        Collections.sort(sortedDepartments, Comparator.comparing(Department::getCode));

        for (Department dept : sortedDepartments) {
            System.out.print(dept.generateReport());
            System.out.println();
        }
    }

    private void generateProgramsReport() {
        System.out.printf("--------------------------------------%n");
        System.out.printf("                PROGRAMS%n");
        System.out.printf("---------------------------------------%n");

        List<Program> sortedPrograms = new ArrayList<>(programs.values());
        sortedPrograms.sort(Comparator.comparing(Program::getCode));

        for (Program program : sortedPrograms) {
            System.out.print(program.generateReport());
            System.out.println();
        }
        System.out.printf("----------------------------------------\n\n");
    }

    private void generateCoursesReport() {
        System.out.printf("---------------------------------------%n");
        System.out.printf("                COURSES%n");
        System.out.printf("---------------------------------------%n");

        List<Course> sortedCourses = getSortedCourses();

        for (Course course : sortedCourses) {
            System.out.print(course.generateReport());
            System.out.println();
        }
        System.out.printf("----------------------------------------\n\n");
    }

    private void generateCourseReports() {
        System.out.printf("----------------------------------------%n");
        System.out.printf("             COURSE REPORTS%n");
        System.out.printf("----------------------------------------%n");

        List<Course> sortedCourses = getSortedCourses();

        for (int i = 0; i < sortedCourses.size(); i++) {
            Course course = sortedCourses.get(i);
            System.out.print(course.generateDetailedReport());
            if (i == sortedCourses.size() - 1) {
                System.out.printf("%n");
            }
            System.out.printf("----------------------------------------%n");
            System.out.println();
        }


    }

    private void generateStudentReports() {
        System.out.printf("----------------------------------------%n");
        System.out.printf("            STUDENT REPORTS%n");
        System.out.printf("----------------------------------------%n");

        List<Student> sortedStudents = new ArrayList<>(students.values());
        Collections.sort(sortedStudents, Comparator.comparing(Student::getId));

        for (int i = 0; i < sortedStudents.size(); i++) {
            Student student = sortedStudents.get(i);
            if(i != 0){
            System.out.printf("%n");
            }
            System.out.print(student.generateDetailedReport());

            if(i==sortedStudents.size()-1){System.out.printf("%n");}
            System.out.printf("----------------------------------------");
            if (i != sortedStudents.size() - 1) {
                System.out.printf("%n");
            }
        }


    }
    /**
     * Sorting courses for right output format with using Lists and collections
     */
    private List<Course> getSortedCourses() {
        Comparator<Course> courseCodeComparator = (c1, c2) -> {
            String code1 = c1.getCode();
            String code2 = c2.getCode();

            String prefix1 = code1.replaceAll("\\d", "");
            String prefix2 = code2.replaceAll("\\d", "");
            int prefixComparison = prefix1.compareTo(prefix2);

            if (prefixComparison != 0) {
                return prefixComparison;
            }

            try {
                int num1 = Integer.parseInt(code1.replaceAll("\\D", ""));
                int num2 = Integer.parseInt(code2.replaceAll("\\D", ""));
                return Integer.compare(num1, num2);
            } catch (NumberFormatException e) {
                return code1.compareTo(code2);
            }
        };

        List<Course> sortedCourses = new ArrayList<>(courses.values());
        Collections.sort(sortedCourses, courseCodeComparator);
        return sortedCourses;
    }
}
