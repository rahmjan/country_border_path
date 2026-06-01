package com.jr.country_border_path.service;

import com.jr.country_border_path.domain.CountryEdge;
import com.jr.country_border_path.domain.CountryNode;
import com.jr.country_border_path.repo.CountryEdgeRepository;
import com.jr.country_border_path.repo.CountryNodeRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * In-memory snapshot of the active search graph. Held as an immutable {@link Snapshot} that is
 * swapped atomically via a {@code volatile} reference, so routing requests never touch the database
 * and never observe a partially-rebuilt graph.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GraphCache {

  private final CountryNodeRepository nodeRepository;
  private final CountryEdgeRepository edgeRepository;

  private volatile Snapshot snapshot = Snapshot.empty();

  /** Current immutable view of the graph. */
  public Snapshot snapshot() {
    return snapshot;
  }

  /** Atomically replaces the in-memory snapshot. */
  public void replace(Snapshot newSnapshot) {
    this.snapshot = newSnapshot;
    log.info(
        "Graph cache updated: {} nodes, {} adjacency lists",
        newSnapshot.nodes().size(),
        newSnapshot.adjacency().size());
  }

  /** Builds the in-memory snapshot from the persisted graph (used on startup). */
  @Transactional(readOnly = true)
  public void reloadFromDb() {
    Set<String> nodes =
        nodeRepository.findAll().stream()
            .map(CountryNode::getCca3)
            .collect(Collectors.toUnmodifiableSet());

    Map<String, List<String>> adjacency = new HashMap<>(nodes.size() * 2);
    for (CountryEdge edge : edgeRepository.findAll()) {
      adjacency.computeIfAbsent(edge.getFromCca3(), k -> new ArrayList<>()).add(edge.getToCca3());
    }

    replace(new Snapshot(nodes, Map.copyOf(adjacency)));
  }

  /** Immutable graph view. {@code loaded} is false until the first successful build. */
  public record Snapshot(Set<String> nodes, Map<String, List<String>> adjacency) {

    static Snapshot empty() {
      return new Snapshot(Set.of(), Map.of());
    }

    public boolean loaded() {
      return !nodes.isEmpty();
    }

    public List<String> neighbours(String cca3) {
      return adjacency.getOrDefault(cca3, List.of());
    }
  }
}
