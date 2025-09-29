package com.certificate.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.certificate.config.JwtConfig;
import com.certificate.dto.CertificateRequest;
import com.certificate.exception.CertificateException;
import com.certificate.model.Certificate;
import com.certificate.model.User;
import com.certificate.repository.CertificateRepository;
import com.certificate.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class CertificateServiceTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtConfig jwtConfig;

    @InjectMocks
    private CertificateService certificateService;

    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_TOKEN = "testToken";

    @BeforeEach
    void setUp() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        SecurityContextHolder.setContext(context);
        context.setAuthentication(new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
            TEST_USERNAME, TEST_TOKEN
        ));
    }

    @Test
    void testCreateCertificate() {
        User user = new User();
        user.setId(1L);
        user.setUsername(TEST_USERNAME);

        CertificateRequest request = new CertificateRequest();
        request.setRecipientName("John Doe");
        request.setCourseName("Java Programming");
        request.setAuthor("Jane Smith");
        request.setIssueDate("2025-07-25");
        request.setTemplateId("default");

        when(userRepository.findByUsername(anyString())).thenReturn(user);
        when(certificateRepository.save(any(Certificate.class))).thenReturn(new Certificate());

        Certificate certificate = certificateService.createCertificate(request);

        assert certificate != null;
    }

    @Test
    void testGetCertificatesByUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername(TEST_USERNAME);

        when(userRepository.findByUsername(anyString())).thenReturn(user);
        when(certificateRepository.findByUserId(any(Long.class))).thenReturn(java.util.Collections.emptyList());

        certificateService.getCertificatesByUser();
    }

    @Test
    void testGetCertificateById() {
        Certificate certificate = new Certificate();
        certificate.setId(1L);

        when(certificateRepository.findById(any(Long.class))).thenReturn(java.util.Optional.of(certificate));

        certificateService.getCertificateById(1L);
    }

    @Test
    void testGetCertificateByIdNotFound() {
        when(certificateRepository.findById(any(Long.class))).thenReturn(java.util.Optional.empty());

        assertThrows(CertificateException.class, () ->
            certificateService.getCertificateById(1L)
        );
    }

    @Test
    void testDeleteCertificate() {
        Certificate certificate = new Certificate();
        certificate.setId(1L);

        when(certificateRepository.findById(any(Long.class))).thenReturn(java.util.Optional.of(certificate));

        certificateService.deleteCertificate(1L);
    }

    @Test
    void testDeleteCertificateNotFound() {
        when(certificateRepository.findById(any(Long.class))).thenReturn(java.util.Optional.empty());

        assertThrows(CertificateException.class, () ->
            certificateService.deleteCertificate(1L)
        );
    }
}
