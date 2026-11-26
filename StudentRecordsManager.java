import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.Random;
import java.util.Stack;
import java.util.StringTokenizer;
import java.util.Vector;

/**
 * StudentRecordsManager.java
 * Main application class for the Student Records Manager.
 * It creates the Swing GUI, stores records, handles events, and manages file I/O.
 */
public class StudentRecordsManager extends JFrame implements ActionListener {

    // GUI components
    private JTextField nameField;
    private JTextField courseField;
    private JTextField markField;
    private JTextArea displayArea;

    private JButton addButton;
    private JButton saveButton;
    private JButton loadButton;
    private JButton displayButton;
    private JButton undoButton;

    // Collections required by the assignment
    private Vector<Student> studentRecords;
    private Stack<Student> undoStack;

    // Utility class for generating random student IDs
    private Random random;

    // File names used for saving and backup
    private static final String DATA_FILE = "students.txt";
    private static final String BACKUP_FILE = "students.bak";

    /**
     * Constructor sets up the GUI, collections, and event listeners.
     */
    public StudentRecordsManager() {
        super("Student Records Manager");

        // Initialize collections
        studentRecords = new Vector<Student>();
        undoStack = new Stack<Student>();
        random = new Random();

        // Build the GUI
        initializeGUI();

        // Handle window closing using WindowAdapter (WindowListener)
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                        StudentRecordsManager.this,
                        "Are you sure you want to exit?",
                        "Exit Confirmation",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {
                    dispose(); // Close the window
                    System.exit(0); // End the application
                }
            }
        });

        // Configure the frame
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(750, 500);
        setLocationRelativeTo(null); // Center the window
        setVisible(true);
    }

    /**
     * Creates and arranges all Swing GUI components.
     */
    private void initializeGUI() {
        // Panel for input labels and text fields
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        inputPanel.add(new JLabel("Student Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Course:"));
        courseField = new JTextField();
        inputPanel.add(courseField);

        inputPanel.add(new JLabel("Mark:"));
        markField = new JTextField();
        inputPanel.add(markField);

        // Panel for buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));

        addButton = new JButton("Add");
        saveButton = new JButton("Save");
        loadButton = new JButton("Load");
        displayButton = new JButton("Display");
        undoButton = new JButton("Undo");

        // Register ActionListener for all buttons
        addButton.addActionListener(this);
        saveButton.addActionListener(this);
        loadButton.addActionListener(this);
        displayButton.addActionListener(this);
        undoButton.addActionListener(this);

        buttonPanel.add(addButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(loadButton);
        buttonPanel.add(displayButton);
        buttonPanel.add(undoButton);

        // Display area for student records inside a JScrollPane
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayArea);

        // Top panel holds input fields and buttons
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Add panels to the frame
        setLayout(new BorderLayout(10, 10));
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Handles button click events using ActionListener.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == addButton) {
            addStudent();
        } else if (source == saveButton) {
            saveRecords();
        } else if (source == loadButton) {
            loadRecords();
        } else if (source == displayButton) {
            displayRecords();
        } else if (source == undoButton) {
            undoLastAdd();
        }
    }

    /**
     * Adds a new student record after validating input.
     * Uses Random for ID generation and GregorianCalendar/Date for date and time.
     */
    private void addStudent() {
        String name = nameField.getText().trim();
        String course = courseField.getText().trim();
        String markText = markField.getText().trim();

        // Basic input validation
        if (name.isEmpty() || course.isEmpty() || markText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields: Name, Course, and Mark.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double mark = Double.parseDouble(markText);

            // Validate mark range
            if (mark < 0 || mark > 100) {
                JOptionPane.showMessageDialog(this,
                        "Mark must be between 0 and 100.",
                        "Invalid Mark",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Generate a unique student ID using Random
            int studentId = generateUniqueId();

            // Capture date and time using GregorianCalendar and Date
            GregorianCalendar calendar = new GregorianCalendar();
            Date dateAdded = calendar.getTime();

            // Create and store the student record
            Student student = new Student(studentId, name, course, mark, dateAdded);
            studentRecords.add(student);

            // Push the newly added student onto the Stack for Undo
            undoStack.push(student);

            JOptionPane.showMessageDialog(this,
                    "Student added successfully!\nGenerated ID: " + studentId,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            clearInputFields();
            displayRecords(); // Refresh display area

        } catch (NumberFormatException ex) {
            // Handle non-numeric mark input
            JOptionPane.showMessageDialog(this,
                    "Invalid mark. Please enter a numeric value between 0 and 100.",
                    "Number Format Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Generates a unique random ID that does not duplicate existing records.
     */
    private int generateUniqueId() {
        int id;
        boolean unique;

        do {
            // Generate ID in a reasonable range, e.g., 1000 to 9999
            id = 1000 + random.nextInt(9000);
            unique = true;

            // Check for duplicates in the existing Vector
            for (int i = 0; i < studentRecords.size(); i++) {
                if (studentRecords.get(i).getStudentId() == id) {
                    unique = false;
                    break;
                }
            }
        } while (!unique);

        return id;
    }

    /**
     * Displays all student records using Enumeration.
     * Demonstrates elements(), hasMoreElements(), and nextElement().
     */
    private void displayRecords() {
        displayArea.setText("");

        if (studentRecords.isEmpty()) {
            displayArea.setText("No student records to display.");
            return;
        }

        StringBuilder builder = new StringBuilder();
        builder.append("=== Student Records ===\n\n");

        // Use Enumeration to traverse the Vector as required
        Enumeration<Student> enumeration = studentRecords.elements();
        while (enumeration.hasMoreElements()) {
            Student student = enumeration.nextElement();
            builder.append(student.toString()).append("\n");
        }

        displayArea.setText(builder.toString());
    }

    /**
     * Undoes the most recently added student record.
     * Uses empty(), peek(), and pop() from Stack.
     * Removes the student from both Stack and Vector.
     */
    private void undoLastAdd() {
        // Check whether the Stack contains records before Undo
        if (undoStack.empty()) {
            JOptionPane.showMessageDialog(this,
                    "No records available to undo.",
                    "Undo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Peek at the most recently added record for confirmation/message
        Student lastAdded = undoStack.peek();

        // Pop removes the most recently added student from the Stack
        Student removedFromStack = undoStack.pop();

        // Ensure the student is also removed from the Vector
        studentRecords.remove(removedFromStack);

        JOptionPane.showMessageDialog(this,
                "Undo successful. Removed record:\n" + removedFromStack.toString(),
                "Undo",
                JOptionPane.INFORMATION_MESSAGE);

        // lastAdded is the same object as removedFromStack; peek() demonstrated above.
        displayRecords();
    }

    /**
     * Saves all student records to students.txt using a character stream.
     * Also creates a backup file students.bak using FileOutputStream (byte stream).
     */
    private void saveRecords() {
        // Save to students.txt using FileWriter/BufferedWriter (character stream)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (int i = 0; i < studentRecords.size(); i++) {
                Student student = studentRecords.get(i);
                writer.write(student.toFileString());
                writer.newLine(); // One student per line
            }

            // Create backup file using FileOutputStream (byte stream)
            createBackupFile();

            JOptionPane.showMessageDialog(this,
                    "Records saved successfully to " + DATA_FILE +
                            "\nBackup created: " + BACKUP_FILE,
                    "Save Successful",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            // Handle IOException appropriately
            JOptionPane.showMessageDialog(this,
                    "Error saving records: " + ex.getMessage(),
                    "File Save Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Creates a backup copy of students.txt as students.bak using FileOutputStream.
     * This demonstrates byte stream output as required.
     */
    private void createBackupFile() throws IOException {
        // Build the same content that was saved to students.txt
        StringBuilder backupContent = new StringBuilder();
        for (int i = 0; i < studentRecords.size(); i++) {
            backupContent.append(studentRecords.get(i).toFileString());
            backupContent.append(System.lineSeparator());
        }

        // Use FileOutputStream to write the backup copy using a byte stream
        try (FileOutputStream fos = new FileOutputStream(BACKUP_FILE)) {
            byte[] bytes = backupContent.toString().getBytes();
            fos.write(bytes);
            fos.flush();
        }
    }

    /**
     * Loads student records from students.txt using FileReader/BufferedReader.
     * Uses StringTokenizer to separate record fields.
     * Rebuilds the Vector<Student> and avoids unnecessary duplication.
     */
    private void loadRecords() {
        Vector<Student> loadedRecords = new Vector<Student>();

        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue; // Skip empty lines
                }

                // Use StringTokenizer to separate the record fields
                StringTokenizer tokenizer = new StringTokenizer(line, ",");

                if (tokenizer.countTokens() < 5) {
                    System.out.println("Skipping invalid record: " + line);
                    continue;
                }

                String idToken = tokenizer.nextToken().trim();
                String name = tokenizer.nextToken().trim();
                String course = tokenizer.nextToken().trim();
                String markToken = tokenizer.nextToken().trim();

                // The date may contain spaces, so combine remaining tokens
                String dateToken = tokenizer.nextToken().trim();
                while (tokenizer.hasMoreTokens()) {
                    dateToken += "," + tokenizer.nextToken().trim();
                }
                // The date format uses space not comma, but we handle safely.
                // Our format is dd/MM/yyyy HH:mm:ss so no commas; this is defensive.

                try {
                    int id = Integer.parseInt(idToken);
                    double mark = Double.parseDouble(markToken);

                    // Reconstruct date using the expected format
                    java.text.SimpleDateFormat sdf =
                            new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                    Date dateAdded = sdf.parse(dateToken);

                    // Reconstruct Student object from saved data
                    Student student = new Student(id, name, course, mark, dateAdded);
                    loadedRecords.add(student);

                } catch (NumberFormatException | java.text.ParseException parseEx) {
                    System.out.println("Skipping invalid record due to parse error: " + line);
                }
            }

            // Rebuild the Vector<Student> - clear old records to avoid unnecessary duplication
            studentRecords.clear();
            studentRecords.addAll(loadedRecords);

            // Clear undo stack because loaded records were not added in this session
            undoStack.clear();

            displayRecords();

            JOptionPane.showMessageDialog(this,
                    "Records loaded successfully from " + DATA_FILE +
                            "\nTotal records loaded: " + studentRecords.size(),
                    "Load Successful",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            // Handle IOException appropriately
            JOptionPane.showMessageDialog(this,
                    "Error loading records: " + ex.getMessage() +
                            "\nMake sure " + DATA_FILE + " exists in the application folder.",
                    "File Load Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Clears the input text fields after adding a student.
     */
    private void clearInputFields() {
        nameField.setText("");
        courseField.setText("");
        markField.setText("");
        nameField.requestFocus();
    }

    /**
     * Returns the Vector of student records.
     * Used by the console search thread to access shared records.
     */
    public Vector<Student> getStudentRecords() {
        return studentRecords;
    }

    /**
     * Main method - entry point of the application.
     * Creates the GUI on the Event Dispatch Thread and starts the console search thread.
     */
    public static void main(String[] args) {
        // Create GUI on the Swing Event Dispatch Thread
        StudentRecordsManager[] managerHolder = new StudentRecordsManager[1];

        try {
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    managerHolder[0] = new StudentRecordsManager();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        StudentRecordsManager manager = managerHolder[0];

        // Start console-based search in a separate thread so it does not freeze the GUI
        StudentSearch studentSearch = new StudentSearch(manager.getStudentRecords());
        Thread searchThread = new Thread(studentSearch);
        searchThread.setDaemon(true); // Daemon thread exits when GUI/application exits
        searchThread.start();
    }
}
