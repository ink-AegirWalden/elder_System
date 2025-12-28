package org.example.elder_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "org.example.elder_system")
public class ElderSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElderSystemApplication.class, args);
    }

}
