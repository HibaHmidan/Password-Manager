// Press Shift twice to open the Search Everywhere dialog and type `show whitespaces`,
// then press Enter. You can now see whitespace characters in your code.
public class Main {
    public static void main(String[] args) {
        Studentmanagement studentManagement = new Studentmanagement();
        studentManagement.addStudent(new Student("Max Mustermann", 12345, "Computer Science"));
        studentManagement.addStudent(new Student("Anna Schmidt", 67890, "Biology"));
        studentManagement.addStudent(new Student("Peter Müller", 11223, "Chemistry"));
        studentManagement.addStudent(new Student("Max Mustermann", 12345, "Computer Science"));

        System.out.println(studentManagement.returnDuplicateStudents()); //Should Return: "Max Mustermann", 12345, "Computer Science"
        System.out.println(studentManagement.getCleanedMapOfStudents()); //Should return: 12345 - "Max Mustermann", 67890 - "Anna Schmidt", 11223 - "Peter Müller"
        System.out.println(studentManagement.getStudents()); //Should return all entries added in line 6-9
        studentManagement.cleanStudentList(); //The redundant students should be removed here
        System.out.println(studentManagement.getStudents()); //Should return only the created Students from line 6-8
        System.out.println(studentManagement.studentExists(new Student("Peter Müller", 11223, "Chemistry"))); //Output should be true
    }
}