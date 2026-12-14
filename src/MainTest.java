public class MainTest {
    public static void main(String[] args) throws Exception {
        EmployeeSQL sql = new EmployeeSQL();
        String next = SmartCounterV1.nextId(sql.getLastId());
        System.out.println("Next ID: " + next);

        String savedId = sql.insertNext(new Employee(next, "Dela Cruz", "Juan", "S", "Male", "2000-05-14",
                "Pasig City", "09171234567", "juan@email.com", "IT", "Programmer",
                "2026-01-15", 25000.00, "Active"), SmartCounterV1::nextId);
        System.out.println("Saved ID: " + savedId);

        for (Employee e : sql.getAll())
            System.out.println(e.getEmpId() + " - " + e.getLastName() + ", " + e.getFirstName());
    }
}