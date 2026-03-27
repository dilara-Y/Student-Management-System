import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * GradeConverter.java for increasing understanding
 */
public class GradeConverter {
    private static final Map<String, Double> GRADE_VALUES = createGradeMap();
    private static Map<String, Double> createGradeMap() {
        Map<String, Double> map = new HashMap<>();
        map.put("A1", 4.00);
        map.put("A2", 3.50);
        map.put("B1", 3.00);
        map.put("B2", 2.50);
        map.put("C1", 2.00);
        map.put("C2", 1.50);
        map.put("D1", 1.00);
        map.put("D2", 0.50);
        map.put("F3", 0.00);
        return Collections.unmodifiableMap(map);
    }
    public static double getGradeValue(String grade) {
        if (!GRADE_VALUES.containsKey(grade)) {
            throw new IllegalArgumentException("Invalid grade");
        }
        return GRADE_VALUES.get(grade);
    }
    public static boolean isValidGrade(String grade) {
        return GRADE_VALUES.containsKey(grade);
    }
}
