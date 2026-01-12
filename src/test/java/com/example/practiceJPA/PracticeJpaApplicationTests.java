//package com.example.practiceJPA;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
//
//import java.util.Collections;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.data.domain.PageImpl;
//import org.springframework.data.domain.Pageable;
//import org.springframework.mock.web.MockHttpSession;
//import org.springframework.test.web.servlet.MockMvc;
//
//import com.booking.cruise.controller.AdminController;
//import com.booking.cruise.repository.PaymentRepository;
//import com.booking.cruise.repository.ReservationRepository;
//import com.booking.cruise.service.AuthService;
//
//@WebMvcTest(AdminController.class)
//public class PracticeJpaApplicationTests {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private ReservationRepository reservationRepository;
//
//    @MockBean
//    private PaymentRepository paymentRepository;
//
//    @MockBean
//    private AuthService authService;
//
//    @Test
//    void testDashboardSuccess() throws Exception {
//        // Setup Admin Session
//        MockHttpSession session = new MockHttpSession();
//        session.setAttribute("role", "ADMIN");
//
//        // Mock repository to return empty page (prevents NullPointerException)
//        when(reservationRepository.findAll(any(Pageable.class)))
//            .thenReturn(new PageImpl<>(Collections.emptyList()));
//
//        mockMvc.perform(get("/admin/dashboard").session(session))
//               .andExpect(status().isOk())
//               .andExpect(view().name("admin-dashboard"));
//    }
//
//    @Test
//    void testDashboardRedirectWhenNotAdmin() throws Exception {
//        // Perform request without session
//        mockMvc.perform(get("/admin/dashboard"))
//               .andExpect(status().is3xxRedirection());
//    }
//}