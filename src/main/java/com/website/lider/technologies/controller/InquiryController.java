package com.website.lider.technologies.controller;

import com.website.lider.technologies.entity.Inquiry;
import com.website.lider.technologies.service.InquiryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inquiries")
@RequiredArgsConstructor
public class InquiryController {

  private final InquiryService inquiryService;

  @PostMapping("/product/{productId}")
  public ResponseEntity<Inquiry> createInquiry(
      @PathVariable Long productId, @RequestBody Inquiry inquiry) {

    return ResponseEntity.ok(inquiryService.createInquiry(productId, inquiry));
  }

  @GetMapping("/{id}")
  public ResponseEntity<Inquiry> getInquiry(@PathVariable Long id) {
    return ResponseEntity.ok(inquiryService.getInquiryById(id));
  }

  @GetMapping("/product/{productId}")
  public ResponseEntity<List<Inquiry>> getByProduct(@PathVariable Long productId) {

    return ResponseEntity.ok(inquiryService.getInquiriesByProduct(productId));
  }
}
