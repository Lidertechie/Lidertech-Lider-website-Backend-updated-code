package com.website.lider.technologies.service;

import com.website.lider.technologies.entity.CareerApplication;
import com.website.lider.technologies.exception.ResourceNotFoundException;
import com.website.lider.technologies.repository.CareerApplicationRepository;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class CareerApplicationService {

  private final CareerApplicationRepository careerApplicationRepository;
  private final EmailService emailService;
  private final com.website.lider.technologies.repository.PrivateUploadRepository uploads;

  public CareerApplicationService(
          CareerApplicationRepository careerApplicationRepository,
          EmailService emailService,
          com.website.lider.technologies.repository.PrivateUploadRepository uploads) {
    this.careerApplicationRepository = careerApplicationRepository;
    this.emailService = emailService;
    this.uploads = uploads;
  }

  @Transactional
  public CareerApplication apply(CareerApplication application) {
    log.info("Processing career application");

    String url = application.getResumeUrl();
    if (!Boolean.TRUE.equals(application.getTermsAccepted())
            || url == null
            || !url.matches("/api/control/uploads/[a-f0-9]{32}")
            || !uploads.existsById(url.substring(url.lastIndexOf('/') + 1))) {
      log.warn("Career application rejected: missing consent or valid resume");
      throw new org.springframework.web.server.ResponseStatusException(
              org.springframework.http.HttpStatus.BAD_REQUEST,
              "A scanned PDF resume and consent are required.");
    }

    CareerApplication saved = careerApplicationRepository.save(application);
    log.info("Career application saved, id={}", saved.getId());

    emailService.sendApplicantMail(saved);
    emailService.sendAdminMail(saved);
    log.info("Email methods completed for application id={}", saved.getId());

    return saved;
  }

  public List<CareerApplication> getAllApplications() {
    List<CareerApplication> applications = careerApplicationRepository.findAll();
    log.info("Fetched {} career applications", applications.size());
    return applications;
  }

  public CareerApplication getById(Long id) {
    log.debug("Fetching career application, id={}", id);
    return careerApplicationRepository
            .findById(id)
            .orElseThrow(
                    () -> {
                      log.warn("Career application not found, id={}", id);
                      return new ResourceNotFoundException("Application not found with id: " + id);
                    });
  }

  @Transactional
  public void deleteById(Long id) {
    CareerApplication application = getById(id);
    careerApplicationRepository.delete(application);
    log.info("Delete requested for career application, id={}", id);
  }
}