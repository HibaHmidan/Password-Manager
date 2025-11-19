import java.util.*;
import java.util.stream.Collectors;

public class Studentmanagement {
    final List<Student> students = new ArrayList<>();

    public boolean studentExists(Student newStudent) {
        return students.contains(newStudent);
    }

    public void addStudent(Student student) {
        this.students.add(student);
    }

    public List<Student> getStudents() {
        return this.students;
    }

    //Requirement:
    // This method should return all duplicated Students from the field students
    // --> Use a stream
    // --> Return a Hashset without changing the signature
    public Set<Student> returnDuplicateStudents() {
        return students.stream().filter(student -> students.stream().filter(s -> s.equals(student)).count() > 1).collect(Collectors.toCollection(HashSet::new)); // Collecting into a HashSet
    }

    //Requirement:
    // This method should return a map of Student's matricle number and name from the field students.
    // The return value should be cleaned so that no redundant students will be returned
    // The field students shall not be changed
    // --> Return an instance of a HashMap (without changing the signature)
    // --> Student's Matr.Nr. should be unique.
    public Map<Integer, String> getCleanedMapOfStudents() {
        Map<Integer, String> cleanedMap = new LinkedHashMap<>();

        for (Student student : students) {
            cleanedMap.putIfAbsent(student.getMatriculationNumber(), student.getName());
        }
        return cleanedMap;
    }// first we created a map to store the cleaned student list, then iterated through the students list and only added the student if their matriculation number is not already in the map


    //Requirement:
    // This method should clean the list of students (field: students) from redundant students
    // --> Keep the order of students.
    // --> Do not initialise a new students list
    public void cleanStudentList() {
        Set<Student> uniqueStudents = new HashSet<>();
        Iterator<Student> iterator = students.iterator();

        while (iterator.hasNext()) {
            Student student = iterator.next();
            if (!uniqueStudents.add(student)) {
                iterator.remove(); // Remove redundant student
            }
        }
    }

}
