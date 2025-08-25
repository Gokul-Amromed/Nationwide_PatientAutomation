package com.gokul.patient_automation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PatientAutomationApplication {
    public static void main(String[] args) {
        SpringApplication.run(PatientAutomationApplication.class, args);
    }

	}


