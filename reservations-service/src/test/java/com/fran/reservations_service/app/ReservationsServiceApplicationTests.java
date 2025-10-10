package com.fran.reservations_service.app;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fran.reservations_service.app.clients.ITravelCliente;
import com.fran.reservations_service.app.dtos.Travel;
import com.fran.reservations_service.app.exceptions.ResourceNotFoundException;
import com.fran.reservations_service.app.models.Reservation;
import com.fran.reservations_service.app.repositories.IReservationRepository;
import com.fran.reservations_service.app.services.ReservationService;

import feign.FeignException;

@ExtendWith(MockitoExtension.class)
class ReservationsServiceApplicationTests {

	@Mock
	private IReservationRepository reservationRepository;

	@Mock
	private ITravelCliente travelClient;

	@InjectMocks
	private ReservationService reservationService;

	private Reservation mockReservation;
	private Travel mockTravel;
	private final String USER_EMAIL = "test@user.com";
	private final Long TRAVEL_ID = 5L;
	private final Long RESERVATION_ID = 1L;

	@BeforeEach
	void setUp() {
		mockTravel = new Travel();
		mockTravel.setId(TRAVEL_ID);
		mockTravel.setCity("Paris");

		mockReservation = new Reservation();
		mockReservation.setId(RESERVATION_ID);
		mockReservation.setUserEmail(USER_EMAIL);
		mockReservation.setTravelId(TRAVEL_ID);
		mockReservation.setReservationDate(LocalDateTime.now());
	}

	@Test
	void createReservation_ShouldSucceed_WhenTravelExists() {
		when(travelClient.getTravelById(TRAVEL_ID)).thenReturn(mockTravel);
		when(reservationRepository.save(any(Reservation.class))).thenReturn(mockReservation);

		Reservation result = reservationService.createReservation(USER_EMAIL, TRAVEL_ID);

		assertNotNull(result);
		assertEquals(USER_EMAIL, result.getUserEmail());
		assertEquals(TRAVEL_ID, result.getTravelId());

		verify(travelClient, times(1)).getTravelById(TRAVEL_ID);
		verify(reservationRepository, times(1)).save(any(Reservation.class));
	}

	@Test
	void createReservation_ShouldThrowResourceNotFound_WhenTravelIsNull() {
		when(travelClient.getTravelById(TRAVEL_ID)).thenReturn(null);

		ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
			reservationService.createReservation(USER_EMAIL, TRAVEL_ID);
		});

		assertEquals("El viaje con ID: 5 no existe.", exception.getMessage());
		verify(reservationRepository, never()).save(any(Reservation.class));
	}

	@Test
	void createReservation_ShouldThrowRuntimeException_WhenFeignFails() {
		when(travelClient.getTravelById(TRAVEL_ID)).thenThrow(mock(FeignException.class));

		RuntimeException exception = assertThrows(RuntimeException.class, () -> {
			reservationService.createReservation(USER_EMAIL, TRAVEL_ID);
		});

		assertTrue(exception.getMessage().contains("Error al comunicarse con el servicio de viajes"));
		verify(reservationRepository, never()).save(any(Reservation.class));
	}

	@Test
	void getReservationByUser_ShouldReturnReservations() {
		List<Reservation> userReservations = Arrays.asList(mockReservation, new Reservation());
		when(reservationRepository.findByUserEmail(USER_EMAIL)).thenReturn(userReservations);

		List<Reservation> result = reservationService.getReservationByUser(USER_EMAIL);

		assertEquals(2, result.size());
		verify(reservationRepository, times(1)).findByUserEmail(USER_EMAIL);
	}

	@Test
	void deleteReservation_ShouldSucceed_WhenReservationExists() {
		when(reservationRepository.findById(RESERVATION_ID)).thenReturn(Optional.of(mockReservation));
		doNothing().when(reservationRepository).delete(mockReservation);

		assertDoesNotThrow(() -> reservationService.deleteReservation(RESERVATION_ID));

		verify(reservationRepository, times(1)).findById(RESERVATION_ID);
		verify(reservationRepository, times(1)).delete(mockReservation);
	}

	@Test
	void deleteReservation_ShouldThrowResourceNotFound_WhenReservationDoesNotExist() {
		Long nonExistentId = 99L;
		when(reservationRepository.findById(nonExistentId)).thenReturn(Optional.empty());
		
		ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
			reservationService.deleteReservation(nonExistentId);
		});

		assertEquals("La reserva con el id: 99 no existe", exception.getMessage());
		verify(reservationRepository, never()).delete(any(Reservation.class));
	}

}
