package com.jr.country_border_path.service;

import com.jr.country_border_path.domain.Country;
import com.jr.country_border_path.domain.CountryEdge;
import com.jr.country_border_path.domain.CountryNode;
import com.jr.country_border_path.repo.CountryEdgeRepository;
import com.jr.country_border_path.repo.CountryNodeRepository;
import com.jr.country_border_path.repo.CountryRepository;
import com.jr.country_border_path.service.GraphCache.Snapshot;
import com.jr.country_border_path.web.dto.GraphBuildResult;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Transforms the raw {@code country} table into a BFS-optimized graph (nodes + undirected edges,
 * stored both directions) via Spring Data / Hibernate.
 *
 * <p>The rebuild runs in a single transaction that replaces the persisted {@code country_node} /
 * {@code country_edge} contents, so the persisted graph is never half-built. The in-memory search
 * snapshot is swapped only after that transaction commits, so routing never observes an
 * intermediate state.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CountryGraphService {

  private final CountryRepository countryRepository;
  private final CountryNodeRepository nodeRepository;
  private final CountryEdgeRepository edgeRepository;
  private final GraphCache graphCache;

  @Transactional
  public GraphBuildResult rebuild() {
    List<Country> countries = countryRepository.findAll();

    Set<String> nodes = new LinkedHashSet<>();
    for (Country country : countries) {
      nodes.add(country.getCca3());
    }

    // Undirected edges, materialized in both directions; skip borders to unknown countries.
    Map<String, List<String>> adjacency = new HashMap<>(nodes.size() * 2);
    Set<String> seen = new LinkedHashSet<>();
    List<CountryEdge> edges = new ArrayList<>();
    for (Country country : countries) {
      String from = country.getCca3();
      List<String> borders = country.getBorders();
      if (borders == null) {
        continue;
      }
      for (String to : borders) {
        if (!nodes.contains(to)) {
          continue;
        }
        addEdge(seen, edges, adjacency, from, to);
        addEdge(seen, edges, adjacency, to, from);
      }
    }

    // Replace the persisted graph atomically within this transaction.
    edgeRepository.deleteAllInBatch();
    nodeRepository.deleteAllInBatch();
    nodeRepository.saveAll(
        countries.stream().map(c -> new CountryNode(c.getCca3(), c.getNameCommon())).toList());
    edgeRepository.saveAll(edges);

    // Swap the in-memory search snapshot only once the DB changes are committed.
    Snapshot snapshot = new Snapshot(Set.copyOf(nodes), deepCopy(adjacency));
    swapCacheAfterCommit(snapshot);

    log.info("Rebuilt graph: {} nodes, {} edges", nodes.size(), edges.size());
    return new GraphBuildResult(nodes.size(), edges.size(), Instant.now());
  }

  private static void addEdge(
      Set<String> seen,
      List<CountryEdge> edges,
      Map<String, List<String>> adjacency,
      String from,
      String to) {
    if (seen.add(from + '|' + to)) {
      edges.add(new CountryEdge(from, to));
      adjacency.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
    }
  }

  private static Map<String, List<String>> deepCopy(Map<String, List<String>> adjacency) {
    Map<String, List<String>> copy = new HashMap<>(adjacency.size() * 2);
    adjacency.forEach((k, v) -> copy.put(k, List.copyOf(v)));
    return Map.copyOf(copy);
  }

  private void swapCacheAfterCommit(Snapshot snapshot) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(
          new TransactionSynchronization() {
            @Override
            public void afterCommit() {
              graphCache.replace(snapshot);
            }
          });
    } else {
      graphCache.replace(snapshot);
    }
  }
}
