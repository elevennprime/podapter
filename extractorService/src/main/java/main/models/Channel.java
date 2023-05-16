package main.models;

import lombok.Builder;

import java.util.List;

@Builder
public class Channel {
    public String id;
    public String name;
    public String avatarUrl;
    public String bannerUrl;
    public String description;
    public String nextPage;
    public long subscriberCount;
    public boolean verified;
    public List<ContentItem> relatedStreams;
}
