package com.finance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Smart Personal Finance System.
 * 
 * This is a full-stack application with:
 * - Spring Boot REST API backend
 * - React frontend
 * 
 * Demonstrates:
 * - Core Java concepts (Collections, Streams, Lambda, I/O)
 * - OOP principles (Inheritance, Polymorphism, Encapsulation, Abstraction)
 * - Exception Handling (Custom exceptions, try-with-resources)
 * - DSA (Sorting, Searching, HashMap, LinkedList, Priority Queue)
 * - Database (JDBC, Connection Pooling, DAO Pattern)
 * - REST API (Spring Boot, Controllers, DTOs)
 * - Clean Architecture (Layered design, separation of concerns)
 * 
 * @author Rohit
 * @version 1.0.0
 */
@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
        System.out.println("\n" +
                "╔═══════════════════════════════════════════════════════════════╗\n" +
                "║        💰 SMART PERSONAL FINANCE SYSTEM 💰                   ║\n" +
                "║                                                               ║\n" +
                "║   Backend running at: http://localhost:8080                   ║\n" +
                "║   H2 Console: http://localhost:8080/h2-console                ║\n" +
                "║   Frontend: cd frontend && npm run dev                        ║\n" +
                "╚═══════════════════════════════════════════════════════════════╝\n");
    }
}
