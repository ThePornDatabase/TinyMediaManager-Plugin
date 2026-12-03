package org.tinymediamanager.scraper.tpdb;

import org.junit.jupiter.api.Test;
import org.tinymediamanager.core.movie.MovieSearchAndScrapeOptions;
import org.tinymediamanager.scraper.MediaSearchResult;
import org.tinymediamanager.scraper.tpdb.entities.ImageEntity;
import org.tinymediamanager.scraper.tpdb.entities.SceneEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TpdbSearchResultMapperTest {
    @Test
    void retainsEqualScoreReleasesAndUsesAUnitScaleForExactMatches() {
        SceneEntity one = scene("one", "Same title");
        SceneEntity two = scene("two", "Same title");
        var mapped = TpdbSearchResultMapper.map(new JavSearch.Outcome(List.of(one, two), true), options("ABP-548 title"));
        assertEquals(2, mapped.size());
        for (var result : mapped) assertEquals(1.0f, result.getScore());
        assertEquals(List.of("one", "two"), mapped.stream().map(r -> r.getIdAsString("tpdb")).toList());
    }

    @Test
    void originalTitleScoresReflectSimilarityInsteadOfApiPosition() {
        SceneEntity wrong = scene("wrong", "Completely unrelated words");
        SceneEntity right = scene("right", "An Exact Title");
        var mapped = TpdbSearchResultMapper.map(new JavSearch.Outcome(List.of(wrong, right), false), options("An Exact Title"));
        assertEquals("right", mapped.first().getIdAsString("tpdb"));
        assertTrue(mapped.first().getScore() > mapped.last().getScore());
        for (MediaSearchResult result : mapped) {
            assertTrue(Float.isFinite(result.getScore()) && result.getScore() >= 0 && result.getScore() <= 1);
        }
    }

    @Test
    void toleratesAbsentPostersDatesAndTitlesWithoutDroppingTheRelease() {
        SceneEntity missing = new SceneEntity();
        missing.id = "missing";
        var mapped = TpdbSearchResultMapper.map(new JavSearch.Outcome(List.of(missing), false), options("title"));
        assertEquals(1, mapped.size());
        assertTrue(Float.isFinite(mapped.first().getScore()));
    }

    @Test
    void invalidDatesDoNotCrashAndDuplicateUuidsDoNotRepeat() {
        SceneEntity one = scene("one", "Title");
        one.date = "not-a-date";
        var mapped = TpdbSearchResultMapper.map(new JavSearch.Outcome(List.of(one, one), true), options("Title"));
        assertEquals(1, mapped.size());
    }

    private static MovieSearchAndScrapeOptions options(String query) {
        var options = new MovieSearchAndScrapeOptions();
        options.setSearchQuery(query);
        return options;
    }

    private static SceneEntity scene(String id, String title) {
        SceneEntity scene = new SceneEntity();
        scene.id = id;
        scene.title = title;
        scene.date = "2016-12-23";
        scene.posters = new ImageEntity();
        scene.posters.small = "https://example.invalid/poster.jpg";
        return scene;
    }
}
