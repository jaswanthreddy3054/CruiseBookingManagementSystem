package com.booking.cruise.service.test;

import com.booking.cruise.entity.CruisePackage;
import com.booking.cruise.repository.CruiseRepository;
import com.booking.cruise.service.CruiseServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class CruiseServiceImplTest {

	@Mock

	private CruiseRepository cruiseRepository;

	@InjectMocks

	private CruiseServiceImpl cruiseService;

	private CruisePackage cruise;

	@BeforeEach

	void setUp() {

		cruise = new CruisePackage();

		cruise.setId(101);

		cruise.setName("Arabian Sea Explorer");

		cruise.setPrice(25000.0);

		cruise.setStartDate(LocalDate.of(2026, 1, 10));

		cruise.setEndDate(LocalDate.of(2026, 1, 15));

		cruise.setImageUrl("/assets/images/default.jpg");

	}

	// --- ENTITY LOGIC TEST ---

	@Test

	void testGetDuration_Calculation() {

		// 10th to 15th should be 5 days

		assertEquals(5, cruise.getDuration(), "Duration calculation should be correct");

	}

	@Test

	void testGetDuration_NullDates() {

		cruise.setEndDate(null);

		assertEquals(0, cruise.getDuration(), "Should return 0 if dates are missing");

	}

	// --- SERVICE METHOD TESTS ---

	@Test

	void testGetCruiseById_Found() {

		when(cruiseRepository.findById(101)).thenReturn(Optional.of(cruise));

		CruisePackage result = cruiseService.getCruiseById(101);

		assertNotNull(result);

		assertEquals("Arabian Sea Explorer", result.getName());

	}

	@Test

	void testGetCruiseById_NotFound() {

		when(cruiseRepository.findById(999)).thenReturn(Optional.empty());

		assertThrows(RuntimeException.class, () -> cruiseService.getCruiseById(999));

	}

}
