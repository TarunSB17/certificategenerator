package com.certificate.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.certificate.dto.CertificateRequest;
import com.certificate.exception.CertificateException;
import com.certificate.model.Certificate;
import com.certificate.service.CertificateService;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @PostMapping
    public Certificate createCertificate(@RequestBody CertificateRequest request) {
        return certificateService.createCertificate(request);
    }

    @GetMapping("/user")
    public List<Certificate> getUserCertificates() {
        return certificateService.getCertificatesByUser();
    }

    @GetMapping("/{id}")
    public Certificate getCertificate(@PathVariable Long id) {
        return certificateService.getCertificateById(id);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> getCertificatePDF(@PathVariable Long id) throws IOException {
        byte[] pdf = certificateService.getCertificatePDF(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "certificate.pdf");
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }

    @DeleteMapping("/{id}")
    public void deleteCertificate(@PathVariable Long id) {
        certificateService.deleteCertificate(id);
    }
}
