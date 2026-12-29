package com.website.lider.technologies.repository;

import com.website.lider.technologies.entity.Inquiry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

  List<Inquiry> findByProductId(Long productId);
}
