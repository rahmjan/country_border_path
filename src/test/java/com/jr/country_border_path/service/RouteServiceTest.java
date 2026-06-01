package com.jr.country_border_path.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.jr.country_border_path.exception.GraphNotReadyException;
import com.jr.country_border_path.exception.NoRouteException;
import com.jr.country_border_path.exception.UnknownCountryException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RouteServiceTest {

  @Mock private GraphCache graphCache;
  private RouteService routeService;

  @BeforeEach
  void setUp() {
    routeService = new RouteService(graphCache);
  }

  /** Small graph: CZE - AUT - ITA, CZE - DEU - FRA, plus the isolated island AUS. */
  private void loadSampleGraph() {
    Set<String> nodes = Set.of("CZE", "AUT", "ITA", "DEU", "FRA", "AUS");
    Map<String, List<String>> adjacency =
        Map.of(
            "CZE", List.of("AUT", "DEU"),
            "AUT", List.of("CZE", "ITA"),
            "ITA", List.of("AUT"),
            "DEU", List.of("CZE", "FRA"),
            "FRA", List.of("DEU"));
    when(graphCache.snapshot()).thenReturn(new GraphCache.Snapshot(nodes, adjacency));
  }

  @Test
  void findsShortestRoute() {
    loadSampleGraph();
    assertThat(routeService.findRoute("CZE", "ITA")).containsExactly("CZE", "AUT", "ITA");
  }

  @Test
  void normalizesLowercaseInput() {
    loadSampleGraph();
    assertThat(routeService.findRoute("cze", "ita")).containsExactly("CZE", "AUT", "ITA");
  }

  @Test
  void sameOriginAndDestinationReturnsSingleton() {
    loadSampleGraph();
    assertThat(routeService.findRoute("CZE", "CZE")).containsExactly("CZE");
  }

  @Test
  void noRouteToIslandThrows() {
    loadSampleGraph();
    assertThatThrownBy(() -> routeService.findRoute("CZE", "AUS"))
        .isInstanceOf(NoRouteException.class);
  }

  @Test
  void unknownCountryThrows() {
    loadSampleGraph();
    assertThatThrownBy(() -> routeService.findRoute("CZE", "XXX"))
        .isInstanceOf(UnknownCountryException.class);
  }

  @Test
  void graphNotLoadedThrows() {
    when(graphCache.snapshot()).thenReturn(new GraphCache.Snapshot(Set.of(), Map.of()));
    assertThatThrownBy(() -> routeService.findRoute("CZE", "ITA"))
        .isInstanceOf(GraphNotReadyException.class);
  }
}
