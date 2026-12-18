package com.ecommerce.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CustomerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CustomerServiceApplication.class, args);
		
		/*
		 * List<Employee> employees = Arrays.asList(new Employee(1,"A",100.00), new
		 * Employee(2,"B",170.00),new Employee(3,"C",170.00),new
		 * Employee(4,"D",160.00),new Employee(5,"E",120.00),new
		 * Employee(6,"F",200.00));
		 * 
		 * List<Employee> topThree = employees.stream()
		 * .sorted(Comparator.comparingDouble(Employee::getEmpSalary).reversed())
		 * .distinct() // Be careful: ensure equals/hashCode or group by salary first!
		 * .limit(3) .collect(Collectors.toList());
		 * 
		 * System.out.println(topThree);
		 * 
		 * List<Map.Entry<Double, List<Employee>>> topThreeSalaryGroups =
		 * employees.stream() .collect(Collectors.groupingBy(Employee::getEmpSalary))
		 * .entrySet().stream() .sorted(Map.Entry.<Double,
		 * List<Employee>>comparingByKey().reversed()) .limit(3) .toList();
		 * 
		 * System.out.println(topThreeSalaryGroups);
		 * 
		 * Map<Double, Optional<Employee>> firstEmployeeByNamePerSalary =
		 * employees.stream() .collect(Collectors.groupingBy( Employee::getEmpSalary,
		 * Collectors.minBy(Comparator.comparing(Employee::getEmpName,
		 * String::compareToIgnoreCase)) ));
		 * 
		 * System.out.println(firstEmployeeByNamePerSalary);
		 */
	}
}
