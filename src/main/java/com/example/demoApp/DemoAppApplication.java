package com.example.demoApp;

import com.example.demoApp.model.Client;
import com.example.demoApp.model.ClientParticulier;
import com.example.demoApp.model.ClientEntreprise;
import com.example.demoApp.service.GestionnaireFactures;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class DemoAppApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(DemoAppApplication.class, args);

        GestionnaireFactures gestionnaire = context.getBean(GestionnaireFactures.class);


        System.out.println(" Ouvrez: http://localhost:8080");
    }
}