package com.jr.country_border_path.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jr.country_border_path.exception.GraphNotReadyException;
import com.jr.country_border_path.exception.NoRouteException;
import com.jr.country_border_path.exception.UnknownCountryException;
import com.jr.country_border_path.service.RouteService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RoutingController.class)
class RoutingControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private RouteService routeService;

  @Test
  void returnsRoute() throws Exception {
    when(routeService.findRoute("CZE", "ITA")).thenReturn(List.of("CZE", "AUT", "ITA"));

    mockMvc
        .perform(get("/routing/CZE/ITA"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.route[0]").value("CZE"))
        .andExpect(jsonPath("$.route[1]").value("AUT"))
        .andExpect(jsonPath("$.route[2]").value("ITA"));
  }

  @Test
  void noRouteReturns400() throws Exception {
    when(routeService.findRoute("CZE", "AUS")).thenThrow(new NoRouteException("CZE", "AUS"));

    mockMvc.perform(get("/routing/CZE/AUS")).andExpect(status().isBadRequest());
  }

  @Test
  void unknownCountryReturns400() throws Exception {
    when(routeService.findRoute("CZE", "XXX")).thenThrow(new UnknownCountryException("XXX"));

    mockMvc.perform(get("/routing/CZE/XXX")).andExpect(status().isBadRequest());
  }

  @Test
  void graphNotReadyReturns409() throws Exception {
    when(routeService.findRoute("CZE", "ITA")).thenThrow(new GraphNotReadyException());

    mockMvc.perform(get("/routing/CZE/ITA")).andExpect(status().isConflict());
  }
}
