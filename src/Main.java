import java.io.*;

public class Main {
    public static void main(String[] args) {
        if (args.length < 7) {
            System.out.printf("Usage: java Main persons.txt departments.txt programs.txt courses.txt assignments.txt grades.txt output.txt%n");
            return;
        }

        try {

            PrintStream fileOut = new PrintStream(new FileOutputStream(args[6]));
            System.setOut(fileOut);
            System.setErr(fileOut);
            StudentManagementSystem system = new StudentManagementSystem();
            system.loadPersons(args[0]);
            system.loadDepartments(args[1]);
            system.loadPrograms(args[2]);
            system.loadCourses(args[3]);
            system.loadAssignments(args[4]);
            system.loadGrades(args[5]);
            system.generateAllReports();

        } catch (IOException e) {
            System.out.printf("Error: %s%n", e.getMessage());
        }
    }
}