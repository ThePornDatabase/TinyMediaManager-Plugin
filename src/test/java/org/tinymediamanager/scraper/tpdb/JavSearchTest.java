package org.tinymediamanager.scraper.tpdb;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.tinymediamanager.scraper.exceptions.ScrapeException;
import org.tinymediamanager.scraper.tpdb.entities.SceneEntity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.tinymediamanager.scraper.tpdb.TpdbApi.SceneType.*;

class JavSearchTest {
    @Test
    void filtersFuzzyMatchesAndPreservesDistinctExactReleases() throws Exception {
        SceneEntity other = scene("wrong", "abp-348");
        SceneEntity first = scene("one", "abp-548");
        SceneEntity second = scene("two", "ABP548");
        List<String> calls = new ArrayList<>();
        JavSearch search = new JavSearch((q, t) -> { calls.add(q); return List.of(other, first, first, second); });

        var result = search.find("ABP-548 中文标题.中字.x265", JAV);

        assertEquals(List.of(first, second), result.scenes());
        assertTrue(result.exactCodeMatch());
        assertEquals(List.of("ABP-548"), calls);
    }

    @Test
    void fallsBackOnceWithTheUnmodifiedOriginalQuery() throws Exception {
        String original = "[ＡＢＰ－５４８] 世界が終わる日.x265";
        List<String> calls = new ArrayList<>();
        SceneEntity titleMatch = scene("title", "some-other-format");
        JavSearch search = new JavSearch((q, t) -> {
            calls.add(q);
            return q.equals("ABP-548") ? List.of(scene("wrong", "abp-543")) : List.of(titleMatch);
        });

        var result = search.find(original, JAV);

        assertEquals(List.of("ABP-548", original), calls);
        assertEquals(List.of(titleMatch), result.scenes());
        assertFalse(result.exactCodeMatch());
    }

    @Test
    void fallsBackAfterAValidEmptyResponse() throws Exception {
        List<String> calls = new ArrayList<>();
        JavSearch search = new JavSearch((q, t) -> { calls.add(q); return List.of(); });
        assertTrue(search.find("ABP-548 title", JAV).scenes().isEmpty());
        assertEquals(List.of("ABP-548", "ABP-548 title"), calls);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"438_emiri_01_hd|JAV", "ABP-548 ABP-549|JAV",
        "ABP-548 title|SCENE", "ABP-548 title|MOVIE",
        "CARIB-102711-843-1PONDO|JAV", "102816-001-carib-102711-843|JAV",
        "ABP-548 + 02_ABP-549|JAV", "Movie.2024-12-01|JAV"})
    void usesOnlyOriginalQueryWhenCodeLookupIsInapplicable(String original, String mode) throws Exception {
        List<String> calls = new ArrayList<>();
        JavSearch search = new JavSearch((q, t) -> {
            assertEquals(TpdbApi.SceneType.valueOf(mode), t);
            calls.add(q); return List.of();
        });
        search.find(original, TpdbApi.SceneType.valueOf(mode));
        assertEquals(List.of(original), calls);
    }

    @Test
    void doesNotRepeatAnIdenticalCodeQueryOrReturnItsFuzzyMatches() throws Exception {
        List<String> calls = new ArrayList<>();
        JavSearch search = new JavSearch((q, t) -> { calls.add(q); return List.of(scene("other", "abp-348")); });
        assertTrue(search.find("ABP-548", JAV).scenes().isEmpty());
        assertEquals(List.of("ABP-548"), calls);
    }

    @Test
    void propagatesNetworkFailuresWithoutTryingTheOriginalQuery() {
        List<String> calls = new ArrayList<>();
        ScrapeException failure = new ScrapeException(new IOException("offline"));
        JavSearch search = new JavSearch((q, t) -> { calls.add(q); throw failure; });
        assertSame(failure, assertThrows(ScrapeException.class, () -> search.find("ABP-548 title", JAV)));
        assertEquals(List.of("ABP-548"), calls);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "ABP-548|abp_548||true", "ABP-049|abp-49||false", "ABP-548|abp-548 garbage||false",
        "ABP-548|abp-548-abp-549||false", "ABP-548|||false",
        "1PONDO-021022-027|021022_027|1Pondo|true",
        "1PONDO-021022-027|021022_028|1Pondo|false",
        "1PONDO-021022-027|021022_027|Carib|false",
        "1PONDO-021022-027|021022_027||false",
        "1PONDO-021022-027|1pon-021022_027||true",
        "CARIB-102711-843|carib-102711_843||true",
        "CARIB-102711-843|102711-843|Carib|true",
        "CARIB-102711-843|102711-843|Unknown|false",
        "CARIB-102711-843|carib-102711-843|1Pondo|false",
        "CARIB-102711-843|caribbean-102711-843||false",
        "CARIBBEAN-013117-363|caribbean-013117-363||true",
        "FC2-PPV-1234567|FC2_1234567||true"
    })
    void matchesOnlyCompleteCompatibleExternalIdentities(String query, String externalId, String site, boolean matches) {
        var code = JavCodeParser.extract(query).get(0);
        assertEquals(matches, JavCodeParser.matches(code, externalId, site));
    }

    @Test
    void readsTheRealApiExternalIdFieldBeforeMatching() throws Exception {
        SceneEntity dto = new Gson().fromJson("{\"id\":\"one\",\"external_id\":\"abp-548\",\"title\":\"A title\"}", SceneEntity.class);
        var result = new JavSearch((q, t) -> List.of(dto)).find("ABP-548 中文", JAV);
        assertTrue(result.exactCodeMatch());
        assertEquals(List.of(dto), result.scenes());
    }

    private static SceneEntity scene(String id, String code) {
        SceneEntity scene = new SceneEntity();
        scene.id = id;
        scene.title = "Title " + id;
        scene.external_id = code;
        return scene;
    }
}
