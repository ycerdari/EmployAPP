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

    private String civilStatus;
    private String emergencyContactName;
    private String emergencyContactRelationship;
    private String emergencyContactNo;
    private String employmentType;
    private String sssNo;
    private String tinNo;
    private String philhealthNo;
    private String pagibigNo;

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
        this(empId, lastName, firstName, middleInitial, gender, birthDate, address, contactNo, email, department, position, dateHired, salary, status, null, null, null, null, null, null, null, null, null);
    }

    public Employee(String empId, String lastName, String firstName, String middleInitial,
                    String gender, String birthDate, String address, String contactNo,
                    String email, String department, String position, String dateHired,
                    double salary, String status, String civilStatus, String emergencyContactName, String emergencyContactRelationship, String emergencyContactNo, String employmentType, String sssNo, String tinNo, String philhealthNo, String pagibigNo) {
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
        this.civilStatus = civilStatus;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactRelationship = emergencyContactRelationship;
        this.emergencyContactNo = emergencyContactNo;
        this.employmentType = employmentType;
        this.sssNo = sssNo;
        this.tinNo = tinNo;
        this.philhealthNo = philhealthNo;
        this.pagibigNo = pagibigNo;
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
    public String getCivilStatus() { return civilStatus; }
    public String getEmergencyContactName() { return emergencyContactName; }
    public String getEmergencyContactRelationship() { return emergencyContactRelationship; }
    public String getEmergencyContactNo() { return emergencyContactNo; }
    public String getEmploymentType() { return employmentType; }
    public String getSssNo() { return sssNo; }
    public String getTinNo() { return tinNo; }
    public String getPhilhealthNo() { return philhealthNo; }
    public String getPagibigNo() { return pagibigNo; }
}
