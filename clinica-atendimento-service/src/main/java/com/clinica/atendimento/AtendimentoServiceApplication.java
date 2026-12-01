package com.clinica.atendimento;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class AtendimentoServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AtendimentoServiceApplication.class, args);
    }
}
