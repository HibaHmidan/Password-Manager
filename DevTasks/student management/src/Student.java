public class Student {
    private String name;
    private int matriculationNumber;
    private String degree;

    // Konstruktor
    public Student(String name, int matriculationNumber, String studiengang) {
        this.name = name;
        this.matriculationNumber = matriculationNumber;
        this.degree = studiengang;
    }

    // Getter-Methoden
    public String getName() {
        return name;
    }

    public int getMatriculationNumber() {
        return matriculationNumber;
    }

    public String getDegree() {
        return degree;
    }

    @Override
    public String toString() {
        return "(" + "\"" + name + "\", " + matriculationNumber + ", \"" + degree + "\"" + ")";
    }




    // Override equals
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Student student = (Student) obj;
        return matriculationNumber == student.matriculationNumber &&
                name.equals(student.name) &&
                degree.equals(student.degree);
    }

    @Override
    public int hashCode() {
        int result = 17;// A prime number to start with
        result = 31 * result + matriculationNumber;
        result = 31 * result + name.hashCode();
        result = 31 * result + degree.hashCode();
        return result;
    }

}
