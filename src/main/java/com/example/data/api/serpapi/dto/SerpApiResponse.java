package com.example.data.api.serpapi.dto;

import java.util.List;

/**
 * Represents the full structure returned by SerpApi
 * when using engine=google_events.
 */
public class SerpApiResponse {
 public List<SerpApiEvent> events_results;
    public SearchMetadata search_metadata;
    public SearchParameters search_parameters;

    public static class SearchMetadata {
        public String id;
        public String status;
        public String json_endpoint;
    }

    public static class SearchParameters {
        public String engine;
        public String q;
        public String gl;
        public String hl;
    }
}

