package com.jr.country_border_path.service;

import com.jr.country_border_path.exception.GraphNotReadyException;
import com.jr.country_border_path.exception.NoRouteException;
import com.jr.country_border_path.exception.UnknownCountryException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Computes the shortest land route (fewest border crossings) using breadth-first search. */
@Service
@RequiredArgsConstructor
public class RouteService {

  private final GraphCache graphCache;

  /**
   * @return the shortest path of cca3 codes from {@code origin} to {@code destination}, inclusive.
   * @throws GraphNotReadyException if the graph has not been built yet
   * @throws UnknownCountryException if either code is not a known country
   * @throws NoRouteException if no land route connects the two countries
   */
  public List<String> findRoute(String origin, String destination) {
    GraphCache.Snapshot graph = graphCache.snapshot();
    if (!graph.loaded()) {
      throw new GraphNotReadyException();
    }

    String from = normalize(origin);
    String to = normalize(destination);

    if (!graph.nodes().contains(from)) {
      throw new UnknownCountryException(origin);
    }
    if (!graph.nodes().contains(to)) {
      throw new UnknownCountryException(destination);
    }
    if (from.equals(to)) {
      return List.of(from);
    }

    Map<String, String> predecessor = new HashMap<>();
    Set<String> visited = new HashSet<>();
    Deque<String> queue = new ArrayDeque<>();
    queue.add(from);
    visited.add(from);

    while (!queue.isEmpty()) {
      String current = queue.poll();
      for (String neighbour : graph.neighbours(current)) {
        if (visited.add(neighbour)) {
          predecessor.put(neighbour, current);
          if (neighbour.equals(to)) {
            return reconstruct(predecessor, from, to);
          }
          queue.add(neighbour);
        }
      }
    }

    throw new NoRouteException(from, to);
  }

  private static List<String> reconstruct(Map<String, String> predecessor, String from, String to) {
    List<String> path = new ArrayList<>();
    for (String at = to; at != null; at = predecessor.get(at)) {
      path.add(at);
      if (at.equals(from)) {
        break;
      }
    }
    Collections.reverse(path);
    return path;
  }

  private static String normalize(String code) {
    return code == null ? "" : code.trim().toUpperCase();
  }
}
