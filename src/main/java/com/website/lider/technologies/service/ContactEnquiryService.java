package com.website.lider.technologies.service;

import com.website.lider.technologies.entity.ContactEnquiry;
import com.website.lider.technologies.enums.ContactStatus;
import com.website.lider.technologies.exception.ResourceNotFoundException;
import com.website.lider.technologies.repository.ContactEnquiryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactEnquiryService {

  private final ContactEnquiryRepository contactEnquiryRepository;
  private final EmailService emailService;

  public ContactEnquiryService(
      ContactEnquiryRepository contactEnquiryRepository, EmailService emailService) {
    this.contactEnquiryRepository = contactEnquiryRepository;
    this.emailService = emailService;
  }

  @Transactional
  public ContactEnquiry saveContactMessage(ContactEnquiry enquiry) {
    enquiry.setStatus(ContactStatus.NEW);
    ContactEnquiry saved = contactEnquiryRepository.save(enquiry);
    emailService.sendContactUsUserMail(saved);
    emailService.sendContactUsAdminMail(saved);
    return saved;
  }

  public List<ContactEnquiry> getAllEnquiries() {
    return contactEnquiryRepository.findAll();
  }

  public ContactEnquiry getById(Long id) {
    return contactEnquiryRepository
        .findById(id)
        .orElseThrow(
            () -> new ResourceNotFoundException("Contact enquiry not found with id: " + id));
  }

  @Transactional
  public ContactEnquiry updateStatus(Long id, String status) {
    ContactEnquiry enquiry = getById(id);
    try {
      enquiry.setStatus(ContactStatus.valueOf(status.toUpperCase()));
    } catch (IllegalArgumentException e) {
      throw new RuntimeException("Invalid status: " + status + ". Valid: NEW, READ, RESPONDED");
    }
    return contactEnquiryRepository.save(enquiry);
  }

  @Transactional
  public void deleteById(Long id) {
    ContactEnquiry enquiry = getById(id);
    contactEnquiryRepository.delete(enquiry);
  }
}
