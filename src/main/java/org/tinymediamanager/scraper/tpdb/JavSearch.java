package org.tinymediamanager.scraper.tpdb;

import org.tinymediamanager.scraper.exceptions.ScrapeException;
import org.tinymediamanager.scraper.tpdb.entities.SceneEntity;

import java.util.LinkedHashMap;
import java.util.List;

/** Query routing is independent of HTTP and of the tinyMediaManager result mapper. */
final class JavSearch {
    @FunctionalInterface
    interface SearchOperation {
        List<SceneEntity> search(String query, TpdbApi.SceneType type) throws ScrapeException;
    }

    record Outcome(List<SceneEntity> scenes, boolean exactCodeMatch) { }

    private final SearchOperation operation;

    JavSearch(SearchOperation operation) {
        this.operation = operation;
    }

    Outcome find(String original, TpdbApi.SceneType type) throws ScrapeException {
        if (type != TpdbApi.SceneType.JAV) return original(original, type);
        List<JavCodeParser.Code> codes = JavCodeParser.extract(original);
        if (codes.size() != 1) return original(original, type);

        JavCodeParser.Code code = codes.get(0);
        List<SceneEntity> candidates = operation.search(code.value(), type);
        LinkedHashMap<String, SceneEntity> exact = new LinkedHashMap<>();
        for (SceneEntity scene : candidates) {
            if (scene != null && scene.id != null && !scene.id.isBlank()
                && JavCodeParser.matches(code, scene.external_id, scene.site == null ? null : scene.site.name)) {
                exact.putIfAbsent(scene.id, scene);
            }
        }
        if (!exact.isEmpty()) return new Outcome(List.copyOf(exact.values()), true);
        // A pure-code request must not expose fuzzy identities or send the same request twice.
        if (code.value().equals(original)) return new Outcome(List.of(), false);
        return original(original, type);
    }

    private Outcome original(String original, TpdbApi.SceneType type) throws ScrapeException {
        return new Outcome(operation.search(original, type), false);
    }
}
