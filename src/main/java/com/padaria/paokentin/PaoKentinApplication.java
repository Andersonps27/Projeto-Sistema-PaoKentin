package com.padaria.paokentin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PaoKentinApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaoKentinApplication.class, args);

        System.out.println("=== Sistema PãoKentin Iniciado com Sucesso! ===");
        System.out.println("Acesse: http://localhost:8080/paokentin");
        System.out.println("===============================================");
    }
}
