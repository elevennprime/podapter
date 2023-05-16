package main.models;

import lombok.Builder;

import java.util.List;

@Builder
public class StreamPage {
    public String nextPage;
    public List<ContentItem> relatedStreams;
}
