/**
 * Custom exceptions
 */
class InvalidPersonTypeException extends Exception {
    public InvalidPersonTypeException(String message) {
        super(message);
    }
}

class PersonNotFoundException extends Exception {
    public PersonNotFoundException(String message) {
        super(message);
    }
}

class CourseNotFoundException extends Exception {
    public CourseNotFoundException(String message) {
        super(message);
    }
}

class DepartmentNotFoundException extends Exception {
    public DepartmentNotFoundException(String message) {
        super(message);
    }
}

class ProgramNotFoundException extends Exception {
    public ProgramNotFoundException(String message) {
        super(message);
    }
}

class InvalidGradeException extends Exception {
    public InvalidGradeException(String message) {
        super(message);
    }
}