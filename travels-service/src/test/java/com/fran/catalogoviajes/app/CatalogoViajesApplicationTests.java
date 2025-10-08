package com.fran.catalogoviajes.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fran.catalogoviajes.app.entities.Travel;
import com.fran.catalogoviajes.app.repositories.TravelRepository;
import com.fran.catalogoviajes.app.services.TravelService;

@ExtendWith(MockitoExtension.class)
class CatalogoViajesApplicationTests {

	@Mock
	private TravelRepository travelRepository;

	@InjectMocks
	private TravelService travelService;

	private final Travel MOCK_TRAVEL = new Travel(1L, "Madrid", "Spain", "Descipcion M.", 150.0);
	private final Travel MOCK_TRAVEL_2 = new Travel(2L, "Roma", "Italy", "Descipcion R.", 200.0);

	@Test
	void findAll_ShouldReturnListOfTravels() {
		List<Travel> expectedTravels = Arrays.asList(MOCK_TRAVEL, MOCK_TRAVEL_2);
		when(travelRepository.findAll()).thenReturn(expectedTravels);

		List<Travel> result = travelService.findAll();

		assertEquals(2, result.size());
		assertEquals("Madrid", result.get(0).getCity());

		verify(travelRepository, times(1)).findAll();
	}

	@Test
	void findById_ShouldReturnTravel_WhenIdExists() {
		when(travelRepository.findById(1L)).thenReturn(Optional.of(MOCK_TRAVEL));

		Optional<Travel> result = travelService.findById(1L);

		assertTrue(result.isPresent());
		assertEquals(1L, result.get().getId());
		assertEquals("Spain", result.get().getCountry());
	}

	@Test
	void findById_ShouldReturnEmpty_WhenIdDoesNotExist() {
		when(travelRepository.findById(99L)).thenReturn(Optional.empty());

		Optional<Travel> result = travelService.findById(99L);

		assertFalse(result.isPresent());
		verify(travelRepository, times(1)).findById(99L);
	}

	@Test
	void createTrable_ShouldReturnSavedTravel() {

		Travel newTravel = new Travel(null, "Londres", "UK", "Descripción L.", 120.0);
		Travel savedTravel = new Travel(3L, "Londres", "UK", "Descripción L.", 120.0);

		when(travelRepository.save(newTravel)).thenReturn(savedTravel);

		Travel result = travelService.createTrable(newTravel);

		assertNotNull(result.getId());
		assertEquals(3L, result.getId());
		verify(travelRepository, times(1)).save(newTravel);
	}

	@Test
	void update_ShouldModifyAndSaveTravel_WhenIdExists() {

		Long id = 1L;
		Travel existingTravel = new Travel(id, "Antigua", "Guatemala", "Vieja desc", 500.0);
		Travel updatedData = new Travel(id, "Nueva Ciudad", "Nuevo País", "Nueva desc", 600.0);

		when(travelRepository.findById(id)).thenReturn(Optional.of(existingTravel));

		when(travelRepository.save(any(Travel.class))).thenReturn(existingTravel);

		// ACT
		Travel result = travelService.update(id, updatedData);

		assertEquals("Nueva Ciudad", result.getCity());
		assertEquals("Nuevo País", result.getCountry());
		assertEquals(600.0, result.getBasePrice());

		verify(travelRepository, times(1)).findById(id);
		verify(travelRepository, times(1)).save(existingTravel);
	}

	@Test
	void update_ShouldThrowException_WhenIdDoesNotExist() {

		Long id = 99L;
		Travel updatedData = new Travel(id, "Fail", "Fail", "Fail", 1.0);

		when(travelRepository.findById(id)).thenReturn(Optional.empty());

		RuntimeException exception = assertThrows(RuntimeException.class, () -> {
			travelService.update(id, updatedData);
		});

		assertEquals("No se ha encontrado el travel con id: " + id, exception.getMessage());

		verify(travelRepository, never()).save(any(Travel.class));
	}

	@Test
	void deleteById_ShouldCallRepositoryDelete() {
		Long idToDelete = 1L;

		travelService.deleteById(idToDelete);

		verify(travelRepository, times(1)).deleteById(idToDelete);

		verifyNoMoreInteractions(travelRepository);
	}
}
