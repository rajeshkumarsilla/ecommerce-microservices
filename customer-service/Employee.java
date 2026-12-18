package com.ecommerce.customer;

public class Employee {
    public Employee(int empId, String empName, double empSalary) {
		// TODO Auto-generated constructor stub
    	this.empId = empId;
    	this.empName = empName;
    	this.empSalary = empSalary;
	}

	public Integer getEmpId() {
		return empId;
	}

	public void setEmpId(Integer empId) {
		this.empId = empId;
	}

	public String getEmpName() {
		return empName;
	}

	public void setEmpName(String empName) {
		this.empName = empName;
	}

	public Double getEmpSalary() {
		return empSalary;
	}

	public void setEmpSalary(Double empSalary) {
		this.empSalary = empSalary;
	}

	private Integer empId;

    private String empName;

    private Double empSalary;
    
    @Override
    public String toString() {
    	// TODO Auto-generated method stub
    	return this.empId + " "+ this.empName + " "+ this.empSalary;
    }
}