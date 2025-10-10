package com.fran.reservations_service.app;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fran.reservations_service.app.controllers.ReservationController;
import com.fran.reservations_service.app.exceptions.ResourceNotFoundException;
import com.fran.reservations_service.app.models.Reservation;
import com.fran.reservations_service.app.services.ReservationService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService service;

    private final String USER_EMAIL = "test@user.com";
    private final Long TRAVEL_ID = 5L;
    private final Long RESERVATION_ID = 1L;

    @Test
    void createReservation_ShouldReturn201Created_OnSuccess() throws Exception {
        Reservation mockReservation = new Reservation();
        mockReservation.setId(RESERVATION_ID);
        mockReservation.setUserEmail(USER_EMAIL);

        when(service.createReservation(USER_EMAIL, TRAVEL_ID)).thenReturn(mockReservation);

        mockMvc.perform(post("/api/v1/reservations/create/{travelId}", TRAVEL_ID)
                .header("X-User-Email", USER_EMAIL)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(RESERVATION_ID.intValue())))
                .andExpect(jsonPath("$.userEmail", is(USER_EMAIL)));

        verify(service, times(1)).createReservation(USER_EMAIL, TRAVEL_ID);
    }

    @Test
    void createReservation_ShouldReturn404_WhenTravelNotFound() throws Exception {
        when(service.createReservation(USER_EMAIL, TRAVEL_ID))
                .thenThrow(new ResourceNotFoundException("El viaje no existe."));

        mockMvc.perform(post("/api/v1/reservations/create/{travelId}", TRAVEL_ID)
                .header("X-User-Email", USER_EMAIL))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReservation_ShouldReturn204NoContent_OnSuccess() throws Exception {
        doNothing().when(service).deleteReservation(RESERVATION_ID);

        mockMvc.perform(delete("/api/v1/reservations/delete/{id}", RESERVATION_ID))
                .andExpect(status().isNoContent());

        verify(service, times(1)).deleteReservation(RESERVATION_ID);
    }

    @Test
    void deleteReservation_ShouldReturn404NotFound_WhenResourceDoesNotExist() throws Exception {
        doThrow(new ResourceNotFoundException("No existe"))
                .when(service).deleteReservation(RESERVATION_ID);

        mockMvc.perform(delete("/api/v1/reservations/delete/{id}", RESERVATION_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void getReservationsByUser_ShouldReturn200AndList() throws Exception {
        Reservation r1 = new Reservation();
        r1.setId(10L);
        r1.setUserEmail(USER_EMAIL);
        List<Reservation> reservations = Collections.singletonList(r1);

        when(service.getReservationByUser(USER_EMAIL)).thenReturn(reservations);

        mockMvc.perform(get("/api/v1/reservations")
                .header("X-User-Email", USER_EMAIL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(10)))
                .andExpect(jsonPath("$[0].userEmail", is(USER_EMAIL)));

        verify(service, times(1)).getReservationByUser(USER_EMAIL);
    }

}
