package com.website.lider.technologies.service;

import com.website.lider.technologies.entity.Inquiry;
import com.website.lider.technologies.entity.Product;
import com.website.lider.technologies.enums.InquiryStatus;
import com.website.lider.technologies.enums.Priority;
import com.website.lider.technologies.exception.ResourceNotFoundException;
import com.website.lider.technologies.repository.InquiryRepository;
import com.website.lider.technologies.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InquiryService {

  private final InquiryRepository inquiryRepository;
  private final ProductRepository productRepository;
  private final EmailService emailService;

  @Transactional
  public Inquiry createInquiry(Long productId, Inquiry inquiry) {
    Product product =
        productRepository
            .findById(productId)
            .orElseThrow(
                () -> new ResourceNotFoundException("Product not found with id: " + productId));
    if (!Boolean.TRUE.equals(product.getIsActive()))
      throw new ResourceNotFoundException("Product not found");
    inquiry.setId(null);
    inquiry.setStatus(InquiryStatus.NEW);
    inquiry.setPriority(Priority.MEDIUM);
    inquiry.setLeadScore(0);
    inquiry.setSource("WEBSITE");
    inquiry.setAssignedTo(null);
    inquiry.setIpAddress(null);
    inquiry.setCreatedAt(null);
    inquiry.setUpdatedAt(null);
    inquiry.setProduct(product);
    Inquiry saved = inquiryRepository.save(inquiry);
    emailService.sendInquiryCustomerMail(saved);
    emailService.sendInquiryAdminMail(saved);
    return saved;
  }

  public Inquiry getInquiryById(Long id) {
    return inquiryRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Inquiry not found with id: " + id));
  }

  public List<Inquiry> getInquiriesByProduct(Long productId) {
    return inquiryRepository.findByProductId(productId);
  }

  public List<Inquiry> getAllInquiries() {
    return inquiryRepository.findAll();
  }

  @Transactional
  public Inquiry updateStatus(Long id, String status) {
    Inquiry inquiry = getInquiryById(id);
    try {
      inquiry.setStatus(InquiryStatus.valueOf(status.toUpperCase()));
    } catch (IllegalArgumentException e) {
      throw new RuntimeException("Invalid status: " + status);
    }
    return inquiryRepository.save(inquiry);
  }

  @Transactional
  public void deleteById(Long id) {
    Inquiry inquiry = getInquiryById(id);
    inquiryRepository.delete(inquiry);
  }
}
