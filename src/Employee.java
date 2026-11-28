public class Employee {
    // Personal info
    private String empId;
    private String lastName;
    private String firstName;
    private String middleInitial;
    private String gender;
    private String birthDate;
    private String address;
    private String contactNo;
    private String email;

    // Work info
    private String department;
    private String position;
    private String dateHired;
    private String status;
    private double salary;

    public Employee(String empId, String lastName, String firstName, String middleInitial,
                    String gender, String birthDate, String address, String contactNo,
                    String email, String department, String position, String dateHired,
                    double salary, String status) {
        this.empId = empId;
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleInitial = middleInitial;
        this.gender = gender;
        this.birthDate = birthDate;
        this.address = address;
        this.contactNo = contactNo;
        this.email = email;
        this.department = department;
        this.position = position;
        this.dateHired = dateHired;
        this.salary = salary;
        this.status = status;
    }

    public String getEmpId() {
        return empId;
    }
    public String getLastName() {
        return lastName;
    }
    public String getFirstName() {
        return firstName;
    }
    public String getMiddleInitial() {
        return middleInitial;
    }
    public String getGender() {
        return gender;
    }
    public String getBirthDate() {
        return birthDate;
    }
    public String getAddress() {
        return address;
    }
    public String getContactNo() {
        return contactNo;
    }
    public String getEmail() {
        return email;
    }
    public String getDepartment() {
        return department;
    }
    public String getPosition() {
        return position;
    }
    public String getDateHired() {
        return dateHired;
    }
    public double getSalary() {
        return salary;
    }
    public String getStatus() {
        return status;
    }
}