package com.jr.country_border_path.web;

import com.jr.country_border_path.service.RouteService;
import com.jr.country_border_path.web.dto.RouteResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RoutingController {

  private final RouteService routeService;

  @GetMapping("/routing/{origin}/{destination}")
  public RouteResponse route(@PathVariable String origin, @PathVariable String destination) {
    return new RouteResponse(routeService.findRoute(origin, destination));
  }
}
