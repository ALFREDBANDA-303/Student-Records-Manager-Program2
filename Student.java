import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Student.java
 * Represents a single student record in the Student Records Manager application.
 */
public class Student {

    // Fields required by the assignment
    private int studentId;
    private String name;
    private String course;
    private double mark;
    private Date dateAdded;

    // Date format used when saving/loading and displaying records
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    /**
     * Constructor to create a new Student object.
     *
     * @param studentId unique ID generated for the student
     * @param name      student's name
     * @param course    course name
     * @param mark      mark between 0 and 100
     * @param dateAdded date and time the record was created
     */
    public Student(int studentId, String name, String course, double mark, Date dateAdded) {
        this.studentId = studentId;
        this.name = name;
        this.course = course;
        this.mark = mark;
        this.dateAdded = dateAdded;
    }

    // Getter methods
    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getCourse() {
        return course;
    }

    public double getMark() {
        return mark;
    }

    public Date getDateAdded() {
        return dateAdded;
    }

    /**
     * Returns a formatted date string for display and file storage.
     */
    public String getFormattedDate() {
        return DATE_FORMAT.format(dateAdded);
    }

    /**
     * Converts this student record into a comma-separated text line.
     * This format is used when saving records to students.txt.
     */
    public String toFileString() {
        return String.format("%03d", studentId) + "," + name + "," + course + "," + mark + "," + getFormattedDate();
    }

    /**
     * Creates a Student object from a comma-separated line read from the file.
     *
     * @param line one line from students.txt
     * @return Student object reconstructed from the line
     * @throws ParseException if the date cannot be parsed
     * @throws NumberFormatException if ID or mark is not numeric
     */
    public static Student fromFileString(String line) throws ParseException {
        // StringTokenizer is used in the load functionality as required.
        // This helper method parses an already-tokenized or raw line safely.
        String[] parts = line.split(",", 5);
        if (parts.length < 5) {
            throw new IllegalArgumentException("Invalid record format: " + line);
        }

        int id = Integer.parseInt(parts[0].trim());
        String studentName = parts[1].trim();
        String studentCourse = parts[2].trim();
        double studentMark = Double.parseDouble(parts[3].trim());
        Date studentDate = DATE_FORMAT.parse(parts[4].trim());

        return new Student(id, studentName, studentCourse, studentMark, studentDate);
    }

    /**
     * Returns a readable representation of the student record.
     */
    @Override
    public String toString() {
        return "ID: " + String.format("%03d", studentId)
                + " | Name: " + name
                + " | Course: " + course
                + " | Mark: " + mark
                + " | Date Added: " + getFormattedDate();
    }
}
