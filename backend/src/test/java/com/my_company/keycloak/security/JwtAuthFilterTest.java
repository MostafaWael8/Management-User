//package com.my_company.keycloak.security;
//
//import jakarta.servlet.ServletException;
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.mock.web.MockFilterChain;
//import org.springframework.mock.web.MockHttpServletRequest;
//import org.springframework.mock.web.MockHttpServletResponse;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.Authentication;
//
//import java.io.IOException;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayName("JwtAuthFilter Gateway Perimeter Isolation Unit Tests")
//class JwtAuthFilterTest {
//
//    @Mock
//    private JwtUtils jwtUtils;
//
//    @InjectMocks
//    private JwtAuthFilter jwtAuthFilter;
//
//    private MockHttpServletRequest request;
//    private MockHttpServletResponse response;
//    private MockFilterChain filterChain;
//
//    @BeforeEach
//    void setUp() {
//        request = new MockHttpServletRequest();
//        response = new MockHttpServletResponse();
//        filterChain = new MockFilterChain();
//        SecurityContextHolder.clearContext();
//    }
//
//    @AfterEach
//    void tearDown() {
//        SecurityContextHolder.clearContext();
//    }
//
//    @Test
//    @DisplayName("TC_01: Should parse claims and populate SecurityContextHolder when a valid Bearer token is provided")
//    void shouldAuthenticateValidToken() throws ServletException, IOException {
//        String token = "valid_mock_jwt_payload";
//        request.addHeader("Authorization", "Bearer " + token);
//
//        when(jwtUtils.validateJwtToken(token)).thenReturn(true);
//        when(jwtUtils.getUsernameFromJwtToken(token)).thenReturn("mostafa");
//        when(jwtUtils.getRolesFromJwtToken(token)).thenReturn("ROLE_ADMIN");
//
//        jwtAuthFilter.doFilterInternal(request, response, filterChain);
//
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        assertNotNull(authentication, "Security context should be populated");
//        assertEquals("mostafa", authentication.getName());
//        assertEquals(2, authentication.getAuthorities().size());
//
//        boolean hasAdminRole = authentication.getAuthorities().stream()
//                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
//        assertTrue(hasAdminRole);
//
//        assertNotNull(filterChain.getRequest(), "Filter chain execution must pass down the line");
//    }
//
//    @Test
//    @DisplayName("TC_02: Should ignore request context setup and continue down chain if Authorization header is missing")
//    void shouldSkipAuthenticationWhenHeaderIsMissing() throws ServletException, IOException {
//        jwtAuthFilter.doFilterInternal(request, response, filterChain);
//
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        assertNull(authentication, "Context must remain completely empty for anonymous actions");
//        verifyNoInteractions(jwtUtils);
//        assertNotNull(filterChain.getRequest());
//    }
//
//    @Test
//    @DisplayName("TC_03: Should skip context population if the header prefix does not match 'Bearer ' formatting")
//    void shouldSkipAuthenticationWhenWrongHeaderPrefix() throws ServletException, IOException {
//        request.addHeader("Authorization", "Basic dXNlcjpwYXNz"); // Standard Basic HTTP format string
//
//        jwtAuthFilter.doFilterInternal(request, response, filterChain);
//
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        assertNull(authentication, "Authentication details must not resolve under unrecognized schema types");
//        verifyNoInteractions(jwtUtils);
//        assertNotNull(filterChain.getRequest());
//    }
//
//    @Test
//    @DisplayName("TC_04: Should refuse authentication context loading if token fails signature checks")
//    void shouldNotAuthenticateWhenTokenIsInvalid() throws ServletException, IOException {
//        String badToken = "expired_or_corrupted_token";
//        request.addHeader("Authorization", "Bearer " + badToken);
//
//        when(jwtUtils.validateJwtToken(badToken)).thenReturn(false);
//
//        jwtAuthFilter.doFilterInternal(request, response, filterChain);
//
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        assertNull(authentication, "Security context must clear or stay null when signature check drops false");
//
//        verify(jwtUtils, never()).getUsernameFromJwtToken(anyString());
//        verify(jwtUtils, never()).getRolesFromJwtToken(anyString());
//        assertNotNull(filterChain.getRequest());
//    }
//}