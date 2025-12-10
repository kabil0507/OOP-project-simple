/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.studentgradesystem;

import java.io.*;
import java.util.*;

public class StudentGradeSystem {
    private static final String BINARY_FILE = "student_data.dat";
    private static final String TEXT_FILE = "student_data.txt";
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StudentManager manager = new StudentManager();
        

        manager.loadFromFile(BINARY_FILE);
        
        System.out.println("=== Student Grade Management System ===");
        
        while (true) {
            System.out.println("\nMenu Options:");
            System.out.println("1. Add New Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student Marks");
            System.out.println("5. Delete Student");
            System.out.println("6. Save Data to Binary File");
            System.out.println("7. Import from Text File");
            System.out.println("8. Export to Text File");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                
                switch (choice) {
                    case 1:
                        manager.addStudent(scanner);
                        break;
                    case 2:
                        manager.displayAllStudents();
                        break;
                    case 3:
                        manager.searchStudent(scanner);
                        break;
                    case 4:
                        manager.updateStudentMarks(scanner);
                        break;
                    case 5:
                        manager.deleteStudent(scanner);
                        break;
                    case 6:
                        manager.saveToFile(BINARY_FILE);
                        break;
                    case 7:
                        manager.importFromTextFile(TEXT_FILE);
                        break;
                    case 8:
                        manager.exportToTextFile(TEXT_FILE);
                        break;
                    case 9:
                        System.out.println("Exiting system. Goodbye!");
                        scanner.close();
                        System.exit(0);
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }
}

class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    private String studentId;
    private String name;
    private Map<String, Double> subjects;
    
    public Student(String studentId, String name) {
        this.studentId = studentId;
        this.name = name;
        this.subjects = new HashMap<>();
    }
    
    public void addSubject(String subject, double mark) {
        subjects.put(subject, mark);
    }
    
    public void updateMark(String subject, double newMark) {
        if (subjects.containsKey(subject)) {
            subjects.put(subject, newMark);
        }
    }
    
    public void removeSubject(String subject) {
        subjects.remove(subject);
    }
    
    public double calculateAverage() {
        return subjects.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }
    
    public String calculateGrade() {
        double avg = calculateAverage();
        if (avg >= 90) return "A+";
        if (avg >= 80) return "A";
        if (avg >= 70) return "B";
        if (avg >= 60) return "C";
        if (avg >= 50) return "D";
        return "F";
    }
    
    
    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public Map<String, Double> getSubjects() { return new HashMap<>(subjects); }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(studentId).append("\n");
        sb.append("Name: ").append(name).append("\n");
        sb.append("Subjects:\n");
        subjects.forEach((sub, mark) -> 
            sb.append(" - ").append(sub).append(": ").append(mark).append("\n"));
        sb.append("Average: ").append(String.format("%.2f", calculateAverage())).append("\n");
        sb.append("Grade: ").append(calculateGrade()).append("\n");
        return sb.toString();
    }
}

class StudentManager {
    private List<Student> students;
    
    public StudentManager() {
        students = new ArrayList<>();
    }
    
    public void addStudent(Scanner scanner) {
        System.out.print("Enter student ID: ");
        String id = scanner.nextLine();
        
        System.out.print("Enter student name: ");
        String name = scanner.nextLine();
        
        Student student = new Student(id, name);
        
        System.out.println("Enter subjects and marks (enter 'done' when finished):");
        while (true) {
            System.out.print("Subject name (or 'done'): ");
            String subject = scanner.nextLine();
            if (subject.equalsIgnoreCase("done")) break;
            
            try {
                System.out.print("Mark for " + subject + ": ");
                double mark = Double.parseDouble(scanner.nextLine());
                student.addSubject(subject, mark);
            } catch (NumberFormatException e) {
                System.out.println("Invalid mark. Please enter a number.");
            }
        }
        
        students.add(student);
        System.out.println("Student added successfully!");
    }
    
    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students in the system.");
            return;
        }
        
        System.out.println("\n=== All Students ===");
        students.forEach(System.out::println);
    }
    
    public void searchStudent(Scanner scanner) {
        System.out.print("Enter student ID to search: ");
        String id = scanner.nextLine();
        
        students.stream()
            .filter(s -> s.getStudentId().equalsIgnoreCase(id))
            .findFirst()
            .ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Student not found.")
            );
    }
    
    public void updateStudentMarks(Scanner scanner) {
        System.out.print("Enter student ID to update: ");
        String id = scanner.nextLine();
        
        for (Student student : students) {
            if (student.getStudentId().equalsIgnoreCase(id)) {
                System.out.println("Current subjects:");
                student.getSubjects().forEach((sub, mark) -> 
                    System.out.println(sub + ": " + mark));
                
                System.out.print("Enter subject to update: ");
                String subject = scanner.nextLine();
                
                if (student.getSubjects().containsKey(subject)) {
                    try {
                        System.out.print("Enter new mark: ");
                        double newMark = Double.parseDouble(scanner.nextLine());
                        student.updateMark(subject, newMark);
                        System.out.println("Mark updated successfully.");
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid mark entered.");
                    }
                } else {
                    System.out.println("Subject not found for this student.");
                }
                return;
            }
        }
        System.out.println("Student not found.");
    }
    
    public void deleteStudent(Scanner scanner) {
        System.out.print("Enter student ID to delete: ");
        String id = scanner.nextLine();
        
        if (students.removeIf(s -> s.getStudentId().equalsIgnoreCase(id))) {
            System.out.println("Student deleted successfully.");
        } else {
            System.out.println("Student not found.");
        }
    }
    
    // Binary file handling methods
    public void saveToFile(String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            oos.writeObject(students);
            System.out.println("Data saved to binary file successfully.");
        } catch (IOException e) {
            System.out.println("Error saving binary file: " + e.getMessage());
        }
    }
    
    @SuppressWarnings("unchecked")
    public void loadFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("No existing binary file found. Starting with empty system.");
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            students = (List<Student>) ois.readObject();
            System.out.println("Data loaded from binary file successfully.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading binary file: " + e.getMessage());
        }
    }
    

    public void importFromTextFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            students.clear(); // Clear existing data
            String line;
            Student currentStudent = null;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                
                if (line.startsWith("Student ID:")) {
                    String id = line.substring("Student ID:".length()).trim();
                    String name = reader.readLine().substring("Name:".length()).trim();
                    currentStudent = new Student(id, name);
                    students.add(currentStudent);
                    

                    reader.readLine();
                    

                    while (true) {
                        String subjectLine = reader.readLine();
                        if (subjectLine == null || subjectLine.trim().equals("-------------------")) {
                            break;
                        }
                        subjectLine = subjectLine.trim();
                        if (subjectLine.startsWith("- ")) {
                            String[] parts = subjectLine.substring(2).split(":");
                            String subject = parts[0].trim();
                            double mark = Double.parseDouble(parts[1].trim());
                            currentStudent.addSubject(subject, mark);
                        }
                    }
                }
            }
            System.out.println("Data imported from text file successfully.");
        } catch (IOException e) {
            System.out.println("Error importing from text file: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error processing text file: " + e.getMessage());
        }
    }
    
    public void exportToTextFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("=== Student Data ===");
            writer.println();
            
            for (Student student : students) {
                writer.println("Student ID: " + student.getStudentId());
                writer.println("Name: " + student.getName());
                writer.println("Subjects:");
                
                for (Map.Entry<String, Double> entry : student.getSubjects().entrySet()) {
                    writer.println(" - " + entry.getKey() + ": " + entry.getValue());
                }
                
                writer.println("Average: " + String.format("%.2f", student.calculateAverage()));
                writer.println("Grade: " + student.calculateGrade());
                writer.println("\n-------------------\n");
            }
            System.out.println("Data exported to text file successfully.");
        } catch (IOException e) {
            System.out.println("Error exporting to text file: " + e.getMessage());
        }
    }
}
