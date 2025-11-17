package com.flightapp.controller;

import com.flightapp.dto.FlightSearchRequest;
import com.flightapp.entity.FlightInventory;
import com.flightapp.service.FlightService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = FlightController.class)
public class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FlightService flightService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void searchFlights_shouldReturnOk() throws Exception {
        FlightSearchRequest req = new FlightSearchRequest();
        req.setFromPlace("DEL");
        req.setToPlace("BOM");
        req.setJourneyDate(LocalDate.now().plusDays(1));

        when(flightService.searchFlights(req)).thenReturn(List.of());

        mockMvc.perform(post("/api/v1.0/flight/search")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }
}
