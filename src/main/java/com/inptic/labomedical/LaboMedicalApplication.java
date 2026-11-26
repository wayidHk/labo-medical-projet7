package com.inptic.labomedical;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée principal de l'application de gestion du Laboratoire d'Analyses Médicales de l'Estuaire (LAME).
 */
@SpringBootApplication
public class LaboMedicalApplication {

    public static void main(String[] args) {
        SpringApplication.run(LaboMedicalApplication.class, args);
    }
}
