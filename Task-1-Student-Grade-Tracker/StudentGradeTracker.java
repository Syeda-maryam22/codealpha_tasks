import java.util.ArrayList;
import java.util.Scanner;

public class StudentGradeTracker {

   
    static class Student {
        String name;
        int grade;

        Student(String name, int grade) {
            this.name = name;
            this.grade = grade;
        }

        
        char getLetterGrade() {
            if (grade >= 90) return 'A';
            else if (grade >= 75) return 'B';
            else if (grade >= 60) return 'C';
            else if (grade >= 50) return 'D';
            else return 'F';
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Student> students = new ArrayList<>();

        System.out.println("=================================================");
        System.out.println("             STUDENT GRADE TRACKER                ");
        System.out.println("=================================================");

        int num = readPositiveInt(sc, "Enter number of students: ");

        for (int i = 0; i < num; i++) {
            System.out.println("\nStudent " + (i + 1));

            System.out.print("Enter name of the student: ");
            String name = sc.nextLine().trim();
            while (name.isEmpty()) {
                System.out.print("Name cannot be empty. Enter name again: ");
                name = sc.nextLine().trim();
            }

            int grade = readGrade(sc, "Enter grade of the student (0-100): ");

            students.add(new Student(name, grade));
        }

        // ---- Calculations ----
        double total = 0;
        int highest = students.get(0).grade;
        int lowest = students.get(0).grade;

        for (Student s : students) {
            total += s.grade;
            if (s.grade > highest) highest = s.grade;
            if (s.grade < lowest) lowest = s.grade;
        }

        double average = total / students.size();

        // ---- Summary Report ----
        System.out.println("\n===== Summary Report of All Students =====");
        for (Student s : students) {
            System.out.println("Name : " + s.name);
            System.out.println("Grade: " + s.grade + " (" + s.getLetterGrade() + ")");
            System.out.println("----------------------");
        }

        System.out.printf("Average Grade: %.2f%n", average);
        System.out.println("Highest Grade: " + highest);
        System.out.println("Lowest Grade : " + lowest);

        System.out.print("Overall Result: ");
        if (average >= 90) {
            System.out.println("Excellent");
        } else if (average >= 75) {
            System.out.println("Good");
        } else if (average >= 50) {
            System.out.println("Average");
        } else {
            System.out.println("Needs improvement");
        }

        sc.close();
    }

    private static int readPositiveInt(Scanner sc, String prompt) {
        int value;
        while (true) {
            System.out.print(prompt);
            while (!sc.hasNextInt()) {
                System.out.print("Please enter a valid whole number: ");
                sc.next();
            }
            value = sc.nextInt();
            sc.nextLine(); 
            if (value > 0) break;
            System.out.println("Number of students must be greater than 0.");
        }
        return value;
    }

    private static int readGrade(Scanner sc, String prompt) {
        int value;
        while (true) {
            System.out.print(prompt);
            while (!sc.hasNextInt()) {
                System.out.print("Please enter a valid whole number: ");
                sc.next();
            }
            value = sc.nextInt();
            sc.nextLine();
            if (value >= 0 && value <= 100) break;
            System.out.println("Invalid grade! Grade must be between 0 and 100. Try again.");
        }
        return value;
    }
}