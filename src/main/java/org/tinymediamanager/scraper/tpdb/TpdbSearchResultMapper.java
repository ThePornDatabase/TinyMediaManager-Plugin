package org.tinymediamanager.scraper.tpdb;

import org.tinymediamanager.core.movie.MovieSearchAndScrapeOptions;
import org.tinymediamanager.scraper.MediaSearchResult;
import org.tinymediamanager.scraper.entities.MediaType;
import org.tinymediamanager.scraper.tpdb.entities.SceneEntity;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

final class TpdbSearchResultMapper {
    private TpdbSearchResultMapper() { }

    static SortedSet<MediaSearchResult> map(JavSearch.Outcome outcome, MovieSearchAndScrapeOptions options) {
        SortedSet<MediaSearchResult> results = new TreeSet<>(
            Comparator.comparingDouble(MediaSearchResult::getScore).reversed()
                .thenComparing(r -> r.getIdAsString("tpdb")));
        Set<String> seen = new HashSet<>();
        for (SceneEntity scene : outcome.scenes()) {
            if (scene == null || scene.id == null || scene.id.isBlank() || !seen.add(scene.id)) continue;
            MediaSearchResult result = new MediaSearchResult("tpdb", MediaType.MOVIE);
            result.setId("tpdb", scene.id);
            result.setTitle(scene.title == null ? "" : scene.title);
            if (scene.date != null) {
                try {
                    result.setYear(LocalDate.parse(scene.date).getYear());
                } catch (DateTimeParseException ignored) {
                    // Optional dates must not prevent the user from selecting the release.
                }
            }
            if (scene.posters != null) result.setPosterUrl(scene.posters.small);
            if (outcome.exactCodeMatch()) {
                result.setScore(1.0f);
            } else {
                result.calculateScore(options);
                float score = result.getScore();
                result.setScore(Float.isFinite(score) ? Math.max(0.0f, Math.min(1.0f, score)) : 0.0f);
            }
            results.add(result);
        }
        return results;
    }
}
