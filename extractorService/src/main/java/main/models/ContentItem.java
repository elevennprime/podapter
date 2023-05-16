package main.models;

import lombok.experimental.SuperBuilder;

@SuperBuilder
public class ContentItem {
    public String url;

    public ContentItem(String url) {
        this.url = url;
    }
}
