package com.muhammadali.employee_management.config;

import com.muhammadali.employee_management.entity.Department;
import com.muhammadali.employee_management.entity.Employee;
import com.muhammadali.employee_management.entity.Role;
import com.muhammadali.employee_management.entity.Salary;
import com.muhammadali.employee_management.entity.Users;
import com.muhammadali.employee_management.enums.Gender;
import com.muhammadali.employee_management.enums.Status;
import com.muhammadali.employee_management.repository.DepartmentRepository;
import com.muhammadali.employee_management.repository.EmployeeRepository;
import com.muhammadali.employee_management.repository.RoleRepository;
import com.muhammadali.employee_management.repository.SalaryRepository;
import com.muhammadali.employee_management.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

/**
 * Seeds roles, two demo accounts and a small sample dataset on startup,
 * so the API can be explored right away in Swagger UI.
 *
 * Demo accounts:
 *   admin@demo.com / Admin123!  -> ADMIN   (full access)
 *   user@demo.com  / User123!   -> MANAGER (read-only access)
 *
 * Disable with: app.demo.enabled=false
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements ApplicationRunner {

    public static final String DEMO_ADMIN_EMAIL = "admin@demo.com";
    public static final String DEMO_USER_EMAIL = "user@demo.com";

    private final RoleRepository roleRepository;
    private final UsersRepository usersRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final SalaryRepository salaryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Role admin = role("ADMIN");
        role("HR");
        Role manager = role("MANAGER");

        demoUser("demo_admin", DEMO_ADMIN_EMAIL, "Admin123!", admin);
        demoUser("demo_user", DEMO_USER_EMAIL, "User123!", manager);

        if (employeeRepository.count() == 0) {
            seedSampleData();
        }

        log.info("Demo accounts ready: {} (ADMIN), {} (MANAGER, read-only)", DEMO_ADMIN_EMAIL, DEMO_USER_EMAIL);
    }

    private Role role(String name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
    }

    /** Creates the account, or resets its password/role/status so the demo always works. */
    private void demoUser(String username, String email, String rawPassword, Role role) {
        Users user = usersRepository.findByEmail(email).orElseGet(Users::new);
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setStatus(Status.ACTIVE);
        usersRepository.save(user);
    }

    private void seedSampleData() {
        Department engineering = department("Engineering");
        Department hr = department("Human Resources");
        Department sales = department("Sales");
        Department finance = department("Finance");

        List<Employee> employees = employeeRepository.saveAll(List.of(
                employee("Aziz", "Karimov", Gender.MALE, "Backend Developer", engineering, 1994, 2021, Status.ACTIVE),
                employee("Malika", "Rahimova", Gender.FEMALE, "Frontend Developer", engineering, 1997, 2022, Status.ACTIVE),
                employee("Jasur", "Tursunov", Gender.MALE, "DevOps Engineer", engineering, 1991, 2020, Status.ACTIVE),
                employee("Dilnoza", "Yusupova", Gender.FEMALE, "HR Specialist", hr, 1995, 2023, Status.ACTIVE),
                employee("Bekzod", "Aliyev", Gender.MALE, "Recruiter", hr, 1998, 2024, Status.PROBATION),
                employee("Nodira", "Ismoilova", Gender.FEMALE, "Sales Manager", sales, 1990, 2019, Status.ACTIVE),
                employee("Sardor", "Qodirov", Gender.MALE, "Sales Representative", sales, 1999, 2024, Status.ON_LEAVE),
                employee("Kamola", "Ergasheva", Gender.FEMALE, "Accountant", finance, 1993, 2021, Status.ACTIVE)
        ));

        double[] baseSalaries = {2500, 2200, 2800, 1600, 1200, 2100, 1300, 1800};
        for (int i = 0; i < employees.size(); i++) {
            for (int month = 1; month <= 3; month++) {
                salaryRepository.save(Salary.builder()
                        .employee(employees.get(i))
                        .amount(baseSalaries[i])
                        .bonus(month == 3 ? baseSalaries[i] * 0.1 : 0.0)
                        .currency("USD")
                        .paymentDate(Date.valueOf(LocalDate.now().withDayOfMonth(1).minusMonths(3 - month)))
                        .build());
            }
        }
        log.info("Seeded sample data: 4 departments, {} employees, {} salary records",
                employees.size(), employees.size() * 3);
    }

    private Department department(String name) {
        return departmentRepository.findByNameContainingIgnoreCase(name).stream()
                .filter(d -> d.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> departmentRepository.save(Department.builder().name(name).build()));
    }

    private Employee employee(String first, String last, Gender gender, String position,
                              Department department, int birthYear, int hireYear, Status status) {
        return Employee.builder()
                .firstName(first)
                .lastName(last)
                .gender(gender)
                .position(position)
                .department(department)
                .birthDate(LocalDate.of(birthYear, 3, 15))
                .hireDate(LocalDate.of(hireYear, 6, 1))
                .phone("+998 90 123 45 " + (10 + birthYear % 90))
                .status(status)
                .build();
    }
}
