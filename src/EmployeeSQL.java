import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeSQL {

    private Connection connect() throws SQLException {
        return DbConfig.connect();
    }

    // last inserted ID (by seq, not by string sorting); null if table is empty
    public String getLastId() throws SQLException {
        String sql = "SELECT emp_id FROM employee ORDER BY seq DESC LIMIT 1";
        try (Connection con = connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getString("emp_id") : null;
        }
    }

    public void insert(Employee e) throws SQLException {
        insertWithId(e, e.getEmpId());
    }

    /** Generate at save time and retry only MariaDB duplicate-key errors. */
    public String insertNext(Employee e, IdGenerator generator) throws SQLException {
        String candidate = generator.nextId(getLastId());
        for (int attempt = 0; attempt < 32; attempt++) {
            if (candidate == null || candidate.isBlank() || candidate.length() > 30)
                throw new SQLException("Generated employee code is invalid or too long.");
            try {
                insertWithId(e, candidate);
                return candidate;
            } catch (SQLException ex) {
                if (ex.getErrorCode() != 1062 || !"23000".equals(ex.getSQLState())) throw ex;
                if (attempt == 31) throw new SQLException("Could not allocate a unique employee code after 32 attempts.", ex);
                String next = generator.nextId(candidate);
                if (candidate.equals(next)) throw new SQLException("ID generator did not advance.", ex);
                candidate = next;
            }
        }
        throw new SQLException("Could not allocate employee code.");
    }

    private void insertWithId(Employee e, String employeeId) throws SQLException {
        String sql = "INSERT INTO employee (emp_id, last_name, first_name, middle_initial, gender, "
                + "birth_date, address, contact_no, email, department, position, date_hired, "
                + "salary, status, civil_status, emergency_contact_name, emergency_contact_relationship, emergency_contact_no, employment_type, sss_no, tin_no, philhealth_no, pagibig_no, deactivated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,CASE WHEN ?='Inactive' THEN CURRENT_TIMESTAMP ELSE NULL END)";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, employeeId);
            ps.setString(2, e.getLastName());
            ps.setString(3, e.getFirstName());
            ps.setString(4, e.getMiddleInitial());
            ps.setString(5, e.getGender());
            ps.setString(6, e.getBirthDate());
            ps.setString(7, e.getAddress());
            ps.setString(8, e.getContactNo());
            ps.setString(9, e.getEmail());
            ps.setString(10, e.getDepartment());
            ps.setString(11, e.getPosition());
            ps.setString(12, e.getDateHired());
            ps.setDouble(13, e.getSalary());
            ps.setString(14, e.getStatus());
            ps.setString(15, e.getCivilStatus());
            ps.setString(16, e.getEmergencyContactName());
            ps.setString(17, e.getEmergencyContactRelationship());
            ps.setString(18, e.getEmergencyContactNo());
            ps.setString(19, e.getEmploymentType());
            ps.setString(20, e.getSssNo());
            ps.setString(21, e.getTinNo());
            ps.setString(22, e.getPhilhealthNo());
            ps.setString(23, e.getPagibigNo());
            ps.setString(24, e.getStatus());
            ps.executeUpdate();
        }
    }

    public void update(Employee e) throws SQLException {
        String sql = "UPDATE employee SET last_name=?, first_name=?, middle_initial=?, gender=?, "
                + "birth_date=?, address=?, contact_no=?, email=?, department=?, position=?, "
                + "date_hired=?, salary=?, status=?, civil_status=?, emergency_contact_name=?, emergency_contact_relationship=?, emergency_contact_no=?, employment_type=?, sss_no=?, tin_no=?, philhealth_no=?, pagibig_no=?, deactivated_at=CASE WHEN ?='Inactive' THEN COALESCE(deactivated_at,CURRENT_TIMESTAMP) ELSE NULL END WHERE emp_id=?";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getLastName());
            ps.setString(2, e.getFirstName());
            ps.setString(3, e.getMiddleInitial());
            ps.setString(4, e.getGender());
            ps.setString(5, e.getBirthDate());
            ps.setString(6, e.getAddress());
            ps.setString(7, e.getContactNo());
            ps.setString(8, e.getEmail());
            ps.setString(9, e.getDepartment());
            ps.setString(10, e.getPosition());
            ps.setString(11, e.getDateHired());
            ps.setDouble(12, e.getSalary());
            ps.setString(13, e.getStatus());
            ps.setString(14, e.getCivilStatus());
            ps.setString(15, e.getEmergencyContactName());
            ps.setString(16, e.getEmergencyContactRelationship());
            ps.setString(17, e.getEmergencyContactNo());
            ps.setString(18, e.getEmploymentType());
            ps.setString(19, e.getSssNo());
            ps.setString(20, e.getTinNo());
            ps.setString(21, e.getPhilhealthNo());
            ps.setString(22, e.getPagibigNo());
            ps.setString(23, e.getStatus());
            ps.setString(24, e.getEmpId());
            ps.executeUpdate();
        }
    }

    public void deactivate(String empId) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement("UPDATE employee SET status='Inactive', deactivated_at=COALESCE(deactivated_at,CURRENT_TIMESTAMP) WHERE emp_id=?")) {
            ps.setString(1, empId);
            ps.executeUpdate();
        }
    }

    public List<Employee> getAll() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM employee ORDER BY seq";
        try (Connection con = connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Employee(
                        rs.getString("emp_id"), rs.getString("last_name"), rs.getString("first_name"),
                        rs.getString("middle_initial"), rs.getString("gender"),
                        rs.getString("birth_date"), rs.getString("address"), rs.getString("contact_no"),
                        rs.getString("email"), rs.getString("department"), rs.getString("position"),
                        rs.getString("date_hired"), rs.getDouble("salary"), rs.getString("status"), rs.getString("civil_status"), rs.getString("emergency_contact_name"), rs.getString("emergency_contact_relationship"), rs.getString("emergency_contact_no"), rs.getString("employment_type"), rs.getString("sss_no"), rs.getString("tin_no"), rs.getString("philhealth_no"), rs.getString("pagibig_no")));
            }
        }
        return list;
    }
}