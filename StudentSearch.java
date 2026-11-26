import java.util.Scanner;
import java.util.Vector;

/**
 * StudentSearch.java
 * Provides a console-based search option using Scanner.
 * This class implements Runnable so it can run on a separate thread
 * and avoid freezing the Swing GUI.
 */
public class StudentSearch implements Runnable {

    // Reference to the shared student records Vector
    private final Vector<Student> studentRecords;

    /**
     * Constructor receives the shared Vector of student records.
     *
     * @param studentRecords Vector containing all student records
     */
    public StudentSearch(Vector<Student> studentRecords) {
        this.studentRecords = studentRecords;
    }

    /**
     * Runs the console search loop in a separate thread.
     * Users can type a student name to search, or "exit" to stop searching.
     */
    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n=== Console Student Search ===");
        System.out.println("Type a student name to search.");
        System.out.println("Type 'exit' to stop the console search.");
        System.out.println("Note: The Swing GUI remains usable while this search runs.\n");

        while (true) {
            System.out.print("Enter student name to search (or 'exit'): ");
            String searchName = scanner.nextLine().trim();

            // Allow the user to exit the console search loop
            if (searchName.equalsIgnoreCase("exit")) {
                System.out.println("Console search stopped. You can continue using the GUI.");
                break;
            }

            // Validate that the user entered a name
            if (searchName.isEmpty()) {
                System.out.println("Please enter a valid student name.\n");
                continue;
            }

            boolean found = false;

            // Search through the shared Vector. Vector is synchronized,
            // and we synchronize on it during iteration for thread safety.
            synchronized (studentRecords) {
                for (int i = 0; i < studentRecords.size(); i++) {
                    Student student = studentRecords.get(i);
                    if (student.getName().equalsIgnoreCase(searchName)) {
                        System.out.println("Student found:");
                        System.out.println(student);
                        System.out.println();
                        found = true;
                    }
                }
            }

            // Handle case where no matching student is found
            if (!found) {
                System.out.println("No student record found with the name: " + searchName + "\n");
            }
        }

        // Do not close scanner tied to System.in to avoid affecting console input unexpectedly.
    }
}
