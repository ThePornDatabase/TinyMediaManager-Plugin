package org.tinymediamanager.scraper.tpdb.service;

import okhttp3.MediaType;
import okhttp3.ResponseBody;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.tinymediamanager.scraper.tpdb.entities.SceneSearch;
import retrofit2.Response;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerSearchResponseTest {
    @ParameterizedTest
    @ValueSource(ints = {401, 429, 500})
    void reportsHttpErrorsInsteadOfReturningNoResults(int status) {
        Response<SceneSearch> response = Response.error(status, ResponseBody.create(MediaType.get("application/json"), "{}"));
        IOException error = assertThrows(IOException.class, () -> Controller.readSearchResponse(response));
        assertTrue(error.getMessage().contains(Integer.toString(status)));
    }

    @Test
    void rejectsMissingBodyOrMissingData() {
        assertThrows(IOException.class, () -> Controller.readSearchResponse(Response.success(null)));
        assertThrows(IOException.class, () -> Controller.readSearchResponse(Response.success(new SceneSearch())));
    }

    @Test
    void validEmptyDataIsAnOrdinaryMiss() throws Exception {
        SceneSearch search = new SceneSearch();
        search.data = List.of();
        assertSame(search, Controller.readSearchResponse(Response.success(search)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"data\":[null]}", "{\"data\":[{}]}", "{\"data\":[{\"id\":\" \"}]}"})
    void rejectsNonemptyResponsesWithoutAnyUsableRelease(String json) {
        SceneSearch search = new Gson().fromJson(json, SceneSearch.class);
        assertThrows(IOException.class, () -> Controller.readSearchResponse(Response.success(search)));
    }

    @Test
    void acceptsMixedResponsesWithAnIdentifiableRelease() throws Exception {
        SceneSearch search = new Gson().fromJson("{\"data\":[null,{}, {\"id\":\"one\"}]}", SceneSearch.class);
        assertSame(search, Controller.readSearchResponse(Response.success(search)));
    }
}
