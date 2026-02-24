package com.example.harmonify;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;
import java.sql.Connection;

@SpringBootApplication
public class HarmonifyApplication {

    public static void main(String[] args) {
        SpringApplication.run(HarmonifyApplication.class, args);
    }


    @Bean
    public CommandLineRunner testDatabaseConnection(DataSource dataSource) {
        return args -> {
            try {
                System.out.println("Testare conexiune la baza de date...");
                Connection connection = dataSource.getConnection();
                System.out.println("SUCCES! Te-ai conectat la: " + connection.getMetaData().getURL());
                System.out.println("Baza de date folosita: " + connection.getCatalog());
            } catch (Exception e) {
                System.out.println("EROARE CONEXIUNE: " + e.getMessage());
            }
        };
    }
}
