package com.website.lider.technologies.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InquiryResponse {

  private Long inquiryId;

  private String referenceNumber;

  private String estimatedResponseTime;
}
