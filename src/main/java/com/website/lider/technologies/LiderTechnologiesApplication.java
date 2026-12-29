package com.website.lider.technologies;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class LiderTechnologiesApplication {

  public static void main(String[] args) {
    SpringApplication.run(LiderTechnologiesApplication.class, args);
  }
}
