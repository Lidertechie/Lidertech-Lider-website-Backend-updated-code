package com.website.lider.technologies.controller;

import com.website.lider.technologies.entity.CareerApplication;
import com.website.lider.technologies.service.CareerApplicationService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/careers/applications")
@Slf4j
public class CareerApplicationController {

  private final CareerApplicationService careerApplicationService;

  public CareerApplicationController(CareerApplicationService careerApplicationService) {
    this.careerApplicationService = careerApplicationService;
  }

  @PostMapping
  public ResponseEntity<CareerApplication> apply(@RequestBody CareerApplication application) {
    log.info("POST /api/careers/applications received");

    application.setId(null);
    application.setAppliedAt(null);
    CareerApplication saved = careerApplicationService.apply(application);

    log.info("Career application created, id={}", saved.getId());
    return new ResponseEntity<>(saved, HttpStatus.CREATED);
  }

  @GetMapping
  public ResponseEntity<List<CareerApplication>> getAll() {
    log.info("GET /api/careers/applications received");
    return ResponseEntity.ok(careerApplicationService.getAllApplications());
  }

  @GetMapping("/{id}")
  public ResponseEntity<CareerApplication> getById(@PathVariable Long id) {
    log.info("GET /api/careers/applications/{} received", id);
    return ResponseEntity.ok(careerApplicationService.getById(id));
  }
}