//package com.my_company.keycloak.security;
//
//import io.jsonwebtoken.JwtParser;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.security.Keys;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.ActiveProfiles;
//
//import javax.crypto.SecretKey;
//import java.nio.charset.StandardCharsets;
//import java.time.Duration;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@SpringBootTest // 🛠️ Loads your actual Spring Boot configuration ecosystem
//@ActiveProfiles("test") // 💡 THE FIX: Directs Spring to load application-test.yml definitions exclusively
//@DisplayName("JwtUtils YAML Configuration Integration Tests")
//class JwtUtilsTest {
//
//    @Autowired
//    private JwtUtils jwtUtils;
//
//    @Nested
//    @DisplayName("Token Issue and Generation Scope")
//    class TokenGenerationTests {
//
//        @Test
//        @DisplayName("TC_01: Should generate a well-formed signed JWT token payload")
//        void shouldGenerateValidToken() {
//            String token = jwtUtils.generateToken("mostafa", List.of("ROLE_ADMIN", "ROLE_USER"));
//            assertNotNull(token);
//            assertEquals(2, token.chars().filter(ch -> ch == '.').count());
//        }
//    }
//
//    @Nested
//    @DisplayName("Claims Decryption and Extraction Scope")
//    class ClaimsExtractionTests {
//
//        private String testToken;
//
//        @BeforeEach
//        void createFreshToken() {
//            testToken = jwtUtils.generateToken("mostafa.weal", List.of("ROLE_USER"));
//        }
//
//        @Test
//        @DisplayName("TC_02: Should accurately decode and return the token's subject username string")
//        void shouldExtractCorrectUsername() {
//            String username = jwtUtils.getUsernameFromJwtToken(testToken);
//            assertEquals("mostafa.weal", username);
//        }
//
//        @Test
//        @DisplayName("TC_03: Should accurately extract the collection list of security roles from claims")
//        void shouldExtractCorrectRoles() {
//            List<String> roles = jwtUtils.getRolesFromJwtToken(testToken);
//
//            assertNotNull(roles);
//            assertEquals(1, roles.size());
//            assertTrue(roles.contains("ROLE_USER"));
//        }
//    }
//
//    @Nested
//    @DisplayName("Cryptographic Signature Validation Scope")
//    class SignatureValidationTests {
//
//        @Test
//        @DisplayName("TC_04: Should validate a healthy token signature and return true status")
//        void shouldValidateHealthyToken() {
//            String validToken = jwtUtils.generateToken("systemUser", List.of("ROLE_ADMIN"));
//
//            boolean isValid = jwtUtils.validateJwtToken(validToken);
//            assertTrue(isValid);
//        }
//
//        @Test
//        @DisplayName("TC_05: Should catch parsing failures and return false for a tampered signature string")
//        void shouldRejectTamperedTokenSignature() {
//            String cleanToken = jwtUtils.generateToken("mostafa", List.of("ROLE_USER"));
//            String tamperedToken = cleanToken.substring(0, cleanToken.length() - 5) + "ABCDE";
//            boolean isValid = jwtUtils.validateJwtToken(tamperedToken);
//            assertFalse(isValid);
//        }
//
//        @Test
//        @DisplayName("TC_06: Should catch argument handling exceptions and return false for a completely malformed token payload")
//        void shouldRejectMalformedGarbageString() {
//            String garbageInput = "completely-malformed-string-payload-without-dots";
//
//            boolean isValid = jwtUtils.validateJwtToken(garbageInput);
//            assertFalse(isValid);
//        }
//    }
//}