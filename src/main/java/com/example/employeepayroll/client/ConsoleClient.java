package com.example.employeepayroll.client;

import com.example.employeepayroll.dto.EmployeeRequestDTO;
import com.example.employeepayroll.dto.EmployeeResponseDTO;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Scanner;

public class ConsoleClient {

    private static final String BASE = "http://localhost:8080/api/employees";
    private static final RestTemplate rest = new RestTemplate();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {
            printMenu();
            int choice = Integer.parseInt(scanner.nextLine());
            try {
                switch (choice) {
                    case 1 -> create();
                    case 2 -> list();
                    case 3 -> getById();
                    case 4 -> update();
                    case 5 -> delete();
                    case 6 -> search();
                    case 0 -> System.exit(0);
                    default -> System.out.println("Invalid option");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n==== Employee Payroll Menu ====");
        System.out.println("1. Create employee");
        System.out.println("2. List employees");
        System.out.println("3. Get by ID");
        System.out.println("4. Update employee");
        System.out.println("5. Delete employee");
        System.out.println("6. Search by name");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    private static void create() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Department: ");
        String dept = scanner.nextLine();
        System.out.print("Basic salary: ");
        Double basic = Double.parseDouble(scanner.nextLine());

        EmployeeRequestDTO req = EmployeeRequestDTO.builder()
                .name(name)
                .email(email)
                .department(dept)
                .basicSalary(basic)
                .build();

        ResponseEntity<EmployeeResponseDTO> resp =
                rest.postForEntity(BASE, req, EmployeeResponseDTO.class);

        System.out.println("Created: " + resp.getBody());
    }

    private static void list() {
        ResponseEntity<String> resp = rest.getForEntity(BASE, String.class);
        System.out.println(resp.getBody());
    }

    private static void getById() {
        System.out.print("ID: ");
        Long id = Long.parseLong(scanner.nextLine());
        ResponseEntity<EmployeeResponseDTO> resp =
                rest.getForEntity(BASE + "/" + id, EmployeeResponseDTO.class);
        System.out.println(resp.getBody());
    }

    private static void update() {
        System.out.print("ID: ");
        Long id = Long.parseLong(scanner.nextLine());
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Department: ");
        String dept = scanner.nextLine();
        System.out.print("Basic salary: ");
        Double basic = Double.parseDouble(scanner.nextLine());

        EmployeeRequestDTO req = EmployeeRequestDTO.builder()
                .name(name)
                .email(email)
                .department(dept)
                .basicSalary(basic)
                .build();

        HttpEntity<EmployeeRequestDTO> entity = new HttpEntity<>(req);
        ResponseEntity<EmployeeResponseDTO> resp =
                rest.exchange(BASE + "/" + id, HttpMethod.PUT, entity, EmployeeResponseDTO.class);

        System.out.println("Updated: " + resp.getBody());
    }

    private static void delete() {
        System.out.print("ID: ");
        Long id = Long.parseLong(scanner.nextLine());
        rest.delete(BASE + "/" + id);
        System.out.println("Deleted");
    }

    private static void search() {
        System.out.print("Name search: ");
        String name = scanner.nextLine();
        ResponseEntity<String> resp =
                rest.getForEntity(BASE + "/search?name=" + name, String.class);
        System.out.println(resp.getBody());
    }
}
