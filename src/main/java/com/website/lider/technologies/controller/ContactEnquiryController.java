package com.website.lider.technologies.controller;

import com.website.lider.technologies.entity.ContactEnquiry;
import com.website.lider.technologies.service.ContactEnquiryService;
import com.website.lider.technologies.utility.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/contact-enquiries")
public class ContactEnquiryController {

  private final ContactEnquiryService contactEnquiryService;

  public ContactEnquiryController(ContactEnquiryService contactEnquiryService) {
    this.contactEnquiryService = contactEnquiryService;
  }

  @PostMapping
  public ResponseEntity<ApiResponse> submitContact(@Valid @RequestBody ContactEnquiry enquiry) {

    enquiry.setId(null);
    enquiry.setCreatedAt(java.time.LocalDateTime.now());
    ContactEnquiry data = contactEnquiryService.saveContactMessage(enquiry);
    return ResponseEntity.ok(
        ApiResponse.success("Message submitted successfully", HttpStatus.CREATED.value()));
  }
}
