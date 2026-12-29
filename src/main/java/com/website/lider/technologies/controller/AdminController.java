package com.website.lider.technologies.controller;

import com.website.lider.technologies.entity.CareerApplication;
import com.website.lider.technologies.entity.ContactEnquiry;
import com.website.lider.technologies.entity.Inquiry;
import com.website.lider.technologies.entity.Product;
import com.website.lider.technologies.service.CareerApplicationService;
import com.website.lider.technologies.service.ContactEnquiryService;
import com.website.lider.technologies.service.EmailService;
import com.website.lider.technologies.service.InquiryService;
import com.website.lider.technologies.service.ProductService;
import com.website.lider.technologies.utility.ApiResponse;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

  private final ProductService productService;
  private final CareerApplicationService careerApplicationService;
  private final ContactEnquiryService contactEnquiryService;
  private final EmailService emailService;
  private final InquiryService inquiryService;

  /* ============================
  DASHBOARD SUMMARY
  ============================ */

  @GetMapping("/dashboard/summary")
  public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardSummary() {
    log.info("Admin: fetching dashboard summary");

    long totalProducts = productService.getAllActiveProducts().size();
    long totalCareers = careerApplicationService.getAllApplications().size();
    long totalContacts = contactEnquiryService.getAllEnquiries().size();
    long totalInquiries = inquiryService.getAllInquiries().size();

    Map<String, Object> summary =
            Map.of(
                    "totalProducts", totalProducts,
                    "totalCareers", totalCareers,
                    "totalContacts", totalContacts,
                    "totalInquiries", totalInquiries);

    return ResponseEntity.ok(ApiResponse.success("Dashboard summary", summary));
  }

  /* ============================
  PRODUCTS
  ============================ */

  @GetMapping("/products")
  public ResponseEntity<ApiResponse<List<Product>>> getAllProducts() {
    log.info("Admin: fetching all products");
    List<Product> products = productService.getAllProducts();
    return ResponseEntity.ok(ApiResponse.success("Products fetched", products));
  }

  @GetMapping("/products/{id}")
  public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable Long id) {
    log.info("Admin: fetching product id={}", id);
    Product product = productService.getProductById(id);
    return ResponseEntity.ok(ApiResponse.success("Product fetched", product));
  }

  @PostMapping("/products")
  public ResponseEntity<ApiResponse<Product>> createProduct(@RequestBody Product product) {
    log.info("Admin: creating product name={}", product.getName());
    Product created = productService.createProduct(product);
    return ResponseEntity.ok(ApiResponse.success("Product created successfully", created));
  }

  @PutMapping("/products/{id}")
  public ResponseEntity<ApiResponse<Product>> updateProduct(
          @PathVariable Long id, @RequestBody Product product) {
    log.info("Admin: updating product id={}", id);
    Product updated = productService.updateProduct(id, product);
    return ResponseEntity.ok(ApiResponse.success("Product updated successfully", updated));
  }

  @DeleteMapping("/products/{id}")
  public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
    log.info("Admin: deactivating product id={}", id);
    productService.deactivateProduct(id);
    return ResponseEntity.ok(ApiResponse.success("Product deactivated", null));
  }

  /* ============================
  CAREER APPLICATIONS
  ============================ */

  @GetMapping("/careers")
  public ResponseEntity<ApiResponse<List<CareerApplication>>> getAllCareers() {
    log.info("Admin: fetching all career applications");
    List<CareerApplication> applications = careerApplicationService.getAllApplications();
    return ResponseEntity.ok(ApiResponse.success("Career applications fetched", applications));
  }

  @GetMapping("/careers/{id}")
  public ResponseEntity<ApiResponse<CareerApplication>> getCareerById(@PathVariable Long id) {
    log.info("Admin: fetching career application id={}", id);
    CareerApplication application = careerApplicationService.getById(id);
    return ResponseEntity.ok(ApiResponse.success("Application fetched", application));
  }

  @DeleteMapping("/careers/{id}")
  public ResponseEntity<ApiResponse<Void>> deleteCareer(@PathVariable Long id) {
    log.info("Admin: deleting career application id={}", id);
    careerApplicationService.deleteById(id);
    return ResponseEntity.ok(ApiResponse.success("Application deleted", null));
  }

  /* ============================
  CONTACT ENQUIRIES
  ============================ */

  @GetMapping("/contacts")
  public ResponseEntity<ApiResponse<List<ContactEnquiry>>> getAllContacts() {
    log.info("Admin: fetching all contact enquiries");
    List<ContactEnquiry> enquiries = contactEnquiryService.getAllEnquiries();
    return ResponseEntity.ok(ApiResponse.success("Contact enquiries fetched", enquiries));
  }

  @GetMapping("/contacts/{id}")
  public ResponseEntity<ApiResponse<ContactEnquiry>> getContactById(@PathVariable Long id) {
    log.info("Admin: fetching contact enquiry id={}", id);
    ContactEnquiry enquiry = contactEnquiryService.getById(id);
    return ResponseEntity.ok(ApiResponse.success("Contact enquiry fetched", enquiry));
  }

  @PatchMapping("/contacts/{id}/status")
  public ResponseEntity<ApiResponse<ContactEnquiry>> updateContactStatus(
          @PathVariable Long id, @RequestParam String status) {
    log.info("Admin: updating contact id={} status={}", id, status);
    ContactEnquiry updated = contactEnquiryService.updateStatus(id, status);
    return ResponseEntity.ok(ApiResponse.success("Status updated", updated));
  }

  @PostMapping("/contacts/{id}/reply")
  public ResponseEntity<Map<String, String>> replyToContact(
          @PathVariable Long id, @RequestBody Map<String, String> body) {
    String subject = body.getOrDefault("subject", "").replaceAll("[\\r\\n]+", " ").trim();
    String text = body.getOrDefault("message", "").trim();
    if (subject.isEmpty() || subject.length() > 200 || text.isEmpty() || text.length() > 5000) {
      return ResponseEntity.badRequest()
              .body(Map.of("message", "Enter a subject (up to 200) and a reply (up to 5000 characters)."));
    }
    ContactEnquiry enquiry = contactEnquiryService.getById(id);
    try {
      emailService.sendContactReply(enquiry, subject, text);
    } catch (Exception e) {
      log.error("Contact reply email failed for id={}", id, e);
      return ResponseEntity.status(502)
              .body(Map.of("message", "The email could not be sent. Check the mail settings and log."));
    }
    contactEnquiryService.updateStatus(id, "RESPONDED");
    log.info("Admin: replied to contact id={}", id);
    return ResponseEntity.ok(Map.of("message", "Reply sent"));
  }

  @DeleteMapping("/contacts/{id}")
  public ResponseEntity<ApiResponse<Void>> deleteContact(@PathVariable Long id) {
    log.info("Admin: deleting contact enquiry id={}", id);
    contactEnquiryService.deleteById(id);
    return ResponseEntity.ok(ApiResponse.success("Contact enquiry deleted", null));
  }

  /* ============================
  PRODUCT INQUIRIES
  ============================ */

  @GetMapping("/inquiries")
  public ResponseEntity<ApiResponse<List<Inquiry>>> getAllInquiries() {
    log.info("Admin: fetching all product inquiries");
    List<Inquiry> inquiries = inquiryService.getAllInquiries();
    return ResponseEntity.ok(ApiResponse.success("Inquiries fetched", inquiries));
  }

  @GetMapping("/inquiries/{id}")
  public ResponseEntity<ApiResponse<Inquiry>> getInquiryById(@PathVariable Long id) {
    log.info("Admin: fetching inquiry id={}", id);
    Inquiry inquiry = inquiryService.getInquiryById(id);
    return ResponseEntity.ok(ApiResponse.success("Inquiry fetched", inquiry));
  }

  @PatchMapping("/inquiries/{id}/status")
  public ResponseEntity<ApiResponse<Inquiry>> updateInquiryStatus(
          @PathVariable Long id, @RequestParam String status) {
    log.info("Admin: updating inquiry id={} status={}", id, status);
    Inquiry updated = inquiryService.updateStatus(id, status);
    return ResponseEntity.ok(ApiResponse.success("Status updated", updated));
  }

  @DeleteMapping("/inquiries/{id}")
  public ResponseEntity<ApiResponse<Void>> deleteInquiry(@PathVariable Long id) {
    log.info("Admin: deleting inquiry id={}", id);
    inquiryService.deleteById(id);
    return ResponseEntity.ok(ApiResponse.success("Inquiry deleted", null));
  }
}
