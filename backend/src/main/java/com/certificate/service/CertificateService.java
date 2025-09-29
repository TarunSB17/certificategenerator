package com.certificate.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.certificate.config.JwtConfig;
import com.certificate.dto.CertificateRequest;
import com.certificate.exception.CertificateException;
import com.certificate.model.Certificate;
import com.certificate.model.User;
import com.certificate.repository.CertificateRepository;
import com.certificate.repository.UserRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final JwtConfig jwtConfig;

    @Value("${pdf.temp-dir}")
    private String tempDir;

    @Value("${pdf.templates-dir}")
    private String templatesDir;

    public CertificateService(CertificateRepository certificateRepository, UserRepository userRepository, JwtConfig jwtConfig) {
        this.certificateRepository = certificateRepository;
        this.userRepository = userRepository;
        this.jwtConfig = jwtConfig;
    }

    @Transactional
    public Certificate createCertificate(CertificateRequest request) {
        String username = jwtConfig.getUsernameFromToken(
            SecurityContextHolder.getContext().getAuthentication().getCredentials().toString()
        );
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new CertificateException("User not found"));

        Certificate certificate = new Certificate();
        certificate.setUser(user);
        certificate.setRecipientName(request.getRecipientName());
        certificate.setCourseName(request.getCourseName());
        certificate.setAuthor(request.getAuthor());
        certificate.setIssueDate(LocalDateTime.parse(request.getIssueDate()));
        certificate.setTemplateId(request.getTemplateId());
        
        try {
            String fileName = generatePDF(certificate);
            certificate.setFileName(fileName);
            return certificateRepository.save(certificate);
        } catch (Exception e) {
            throw new CertificateException("Failed to generate certificate PDF");
        }
    }

    private String generatePDF(Certificate certificate) throws DocumentException, IOException {
        String fileName = UUID.randomUUID().toString() + ".pdf";
        String filePath = tempDir + File.separator + fileName;

        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        document.add(new Paragraph("Certificate of Completion"));
        document.add(new Paragraph("This is to certify that"));
        document.add(new Paragraph(certificate.getRecipientName()));
        document.add(new Paragraph("has successfully completed the course"));
        document.add(new Paragraph(certificate.getCourseName()));
        document.add(new Paragraph("Issued on " + certificate.getIssueDate().toString()));
        document.add(new Paragraph(certificate.getAuthor()));

        document.close();
        return fileName;
    }

    public List<Certificate> getCertificatesByUser() {
        String username = jwtConfig.getUsernameFromToken(
            SecurityContextHolder.getContext().getAuthentication().getCredentials().toString()
        );
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new CertificateException("User not found"));

        return certificateRepository.findByUserId(user.getId());
    }

    public Certificate getCertificateById(Long id) {
        return certificateRepository.findById(id)
            .orElseThrow(() -> new CertificateException("Certificate not found"));
    }

    public void deleteCertificate(Long id) {
        Certificate certificate = getCertificateById(id);
        String filePath = tempDir + File.separator + certificate.getFileName();
        try {
            Files.deleteIfExists(Paths.get(filePath));
            certificateRepository.delete(certificate);
        } catch (IOException e) {
            throw new CertificateException("Failed to delete certificate");
        }
    }

    public byte[] getCertificatePDF(Long id) {
        Certificate certificate = getCertificateById(id);
        try {
            Path path = Paths.get(tempDir + File.separator + certificate.getFileName());
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new CertificateException("Failed to read certificate PDF");
        }
    }
}
