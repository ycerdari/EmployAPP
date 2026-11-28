public class MainTest {
    public static void main(String[] args) throws Exception {
        EmployeeSQL sql = new EmployeeSQL();
        String next = SmartCounterV1.nextId(sql.getLastId());
        System.out.println("Next ID: " + next);

        sql.insert(new Employee(next, "Dela Cruz", "Juan", "S", "Male", "2000-05-14",
                "Pasig City", "09171234567", "juan@email.com", "IT", "Programmer",
                "2026-01-15", 25000.00, "Active"));

        for (Employee e : sql.getAll())
            System.out.println(e.getEmpId() + " - " + e.getLastName() + ", " + e.getFirstName());
    }
}