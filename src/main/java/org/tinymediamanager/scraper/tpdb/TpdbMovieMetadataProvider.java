package org.tinymediamanager.scraper.tpdb;

import org.tinymediamanager.core.movie.MovieSearchAndScrapeOptions;
import org.tinymediamanager.scraper.MediaMetadata;
import org.tinymediamanager.scraper.MediaSearchResult;
import org.tinymediamanager.scraper.exceptions.NothingFoundException;
import org.tinymediamanager.scraper.exceptions.ScrapeException;
import org.tinymediamanager.scraper.interfaces.IMovieMetadataProvider;
import org.tinymediamanager.scraper.tpdb.entities.SceneEntity;

import java.util.SortedSet;

public class TpdbMovieMetadataProvider extends TpdbMetadataProvider implements IMovieMetadataProvider {
    @Override
    public SortedSet<MediaSearchResult> search(MovieSearchAndScrapeOptions options) throws ScrapeException {
        String apiKey = getProviderInfo().getConfig().getValue("apiKey");
        TpdbApi api = new TpdbApi(apiKey);
        TpdbApi.SceneType type = api.getType(getProviderInfo().getConfig().getValue("type"));

        JavSearch.Outcome outcome = new JavSearch(api::searchScenes).find(options.getSearchQuery(), type);
        SortedSet<MediaSearchResult> results = TpdbSearchResultMapper.map(outcome, options);
        if (results.isEmpty()) throw new NothingFoundException();
        return results;
    }

    @Override
    public MediaMetadata getMetadata(MovieSearchAndScrapeOptions options) throws ScrapeException {
        String apiKey = this.getProviderInfo().getConfig().getValue("apiKey");
        TpdbApi api = new TpdbApi(apiKey);
        TpdbApi.SceneType type = api.getType(getProviderInfo().getConfig().getValue("type"));

        SceneEntity scene = null;

        String id = options.getIdAsString(getId());
        if (id != null) {
            try {
                scene = api.getScene(id, type);
            } catch (Exception e) {
                throw new ScrapeException(e);
            }
        }

        return api.setMediaMetadata(scene);
    }
}
