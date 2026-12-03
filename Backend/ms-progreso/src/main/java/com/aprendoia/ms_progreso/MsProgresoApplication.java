package com.aprendoia.ms_progreso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MsProgresoApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsProgresoApplication.class, args);
    }
}