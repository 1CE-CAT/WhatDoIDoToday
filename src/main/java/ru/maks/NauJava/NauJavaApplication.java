package ru.maks.NauJava;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NauJavaApplication {

    /**
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(NauJavaApplication.class, args);
    }
}