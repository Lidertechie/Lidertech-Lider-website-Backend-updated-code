package com.website.lider.technologies.service;

import com.website.lider.technologies.entity.CareerApplication;
import com.website.lider.technologies.entity.ContactEnquiry;
import com.website.lider.technologies.entity.Inquiry;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
@Slf4j
public class EmailService {

  private final JavaMailSender mailSender;
  private final SpringTemplateEngine templateEngine;

  @Value("${app.inquiry.notification.email}")
  private String adminEmail;

  @Value("${spring.mail.username}")
  private String mailUsername;

  /** Sent while the admin waits, so a mail failure is reported instead of only logged. */
  public void sendContactReply(ContactEnquiry enquiry, String subject, String text)
          throws MessagingException {
    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
    helper.setFrom(mailUsername);
    helper.setTo(enquiry.getEmail());
    helper.setReplyTo(adminEmail);
    helper.setBcc(adminEmail); // the team's copy of what was sent
    helper.setSubject(subject);
    helper.setText(text, false);
    mailSender.send(message);
  }

  public EmailService(JavaMailSender mailSender, SpringTemplateEngine templateEngine) {
    this.mailSender = mailSender;
    this.templateEngine = templateEngine;
  }

  /* ======================
  EMAIL TO APPLICANT
  ====================== */
  @Async
  public void sendApplicantMail(CareerApplication application) {

    try {
      Context context = new Context();
      context.setVariable("name", application.getFirstName() + " " + application.getLastName());
      context.setVariable("email", application.getEmail());
      context.setVariable("phone", application.getPhoneNumber());
      context.setVariable("education", application.getEducation());

      String htmlContent = templateEngine.process("career-applicant-mail", context);

      sendHtmlMail(application.getEmail(), "Application Received – Lider Technology", htmlContent);
    } catch (Exception e) {
      log.error("Failed to send applicant email", e);
    }
  }

  /* ======================
  EMAIL TO ADMIN
  ====================== */
  @Async
  public void sendAdminMail(CareerApplication application) {

    try {
      Context context = new Context();
      context.setVariable("name", application.getFirstName() + " " + application.getLastName());
      context.setVariable("email", application.getEmail());
      context.setVariable("phone", application.getPhoneNumber());
      context.setVariable("state", application.getState());
      context.setVariable("employmentStatus", application.getEmploymentStatus());
      context.setVariable("education", application.getEducation());

      String htmlContent = templateEngine.process("career-admin-mail", context);

      sendHtmlMail(adminEmail, "New Career Application Received", htmlContent);
    } catch (Exception e) {
      log.error("Failed to send admin email", e);
    }
  }

  /* ======================
  COMMON MAIL METHOD
  ====================== */
  private void sendHtmlMail(String to, String subject, String htmlContent)
          throws MessagingException {

    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
    helper.setFrom("enquiry@lidertechnology.com");
    helper.setTo(to);
    helper.setSubject(subject);
    helper.setText(htmlContent, true);

    mailSender.send(message);
  }

  /* ======================
  EMAIL TO CUSTOMER
  ====================== */
  @Async
  public void sendInquiryCustomerMail(Inquiry inquiry) {
    try {
      Context context = new Context();
      context.setVariable("name", inquiry.getCustomerName());
      context.setVariable("product", inquiry.getProduct().getName());
      context.setVariable("message", inquiry.getMessage());

      String html = templateEngine.process("inquiry-customer-mail", context);

      sendInquiryHtmlMail(
              inquiry.getEmail(), "We received your inquiry – Lider Technologies", html);
    } catch (Exception e) {
      log.error("Customer inquiry email failed", e);
    }
  }

  /* ======================
  EMAIL TO ADMIN
  ====================== */
  @Async
  public void sendInquiryAdminMail(Inquiry inquiry) {
    try {
      Context context = new Context();
      context.setVariable("name", inquiry.getCustomerName());
      context.setVariable("email", inquiry.getEmail());
      context.setVariable("phone", inquiry.getPhone());
      context.setVariable("product", inquiry.getProduct().getName());
      context.setVariable("message", inquiry.getMessage());

      String html = templateEngine.process("inquiry-admin-mail", context);

      sendInquiryHtmlMail(adminEmail, "New Product Inquiry Received", html);
    } catch (Exception e) {
      log.error("Admin inquiry email failed", e);
    }
  }

  /* ======================
  COMMON MAIL METHOD
  ====================== */
  private void sendInquiryHtmlMail(String to, String subject, String htmlContent)
          throws MessagingException {

    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
    helper.setFrom("enquiry@lidertechnology.com");
    helper.setTo(to);
    helper.setSubject(subject);
    helper.setText(htmlContent, true);

    mailSender.send(message);
  }

  /* ======================
  EMAIL TO USER
  ====================== */
  @Async
  public void sendContactUsUserMail(ContactEnquiry enquiry) {
    try {
      Context context = new Context();
      context.setVariable("name", enquiry.getName());
      context.setVariable("subject", enquiry.getSubject());
      context.setVariable("message", enquiry.getMessage());

      String html = templateEngine.process("contact-user-mail", context);

      sendContactUsHtmlMail(
              enquiry.getEmail(), "We received your message – Lider Technologies", html);
    } catch (Exception e) {
      log.error("Contact enquiry user email failed", e);
    }
  }

  /* ======================
  EMAIL TO ADMIN
  ====================== */
  @Async
  public void sendContactUsAdminMail(ContactEnquiry enquiry) {
    try {
      Context context = new Context();
      context.setVariable("name", enquiry.getName());
      context.setVariable("email", enquiry.getEmail());
      context.setVariable("phone", enquiry.getPhone());
      context.setVariable("subject", enquiry.getSubject());
      context.setVariable("message", enquiry.getMessage());

      String html = templateEngine.process("contact-admin-mail", context);

      sendContactUsHtmlMail(adminEmail, "New Contact Enquiry Received", html);
    } catch (Exception e) {
      log.error("Contact enquiry admin email failed", e);
    }
  }

  private void sendContactUsHtmlMail(String to, String subject, String htmlContent)
          throws MessagingException {

    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
    helper.setFrom("enquiry@lidertechnology.com");
    helper.setTo(to);
    helper.setSubject(subject);
    helper.setText(htmlContent, true);

    mailSender.send(message);
  }
}
