package main.models;

import lombok.Builder;

import java.util.List;

@Builder
public class Playlist {
    public String name;
    public String thumbnailUrl;
    public String bannerUrl;
    public String nextpage;
    public String uploader;
    public String uploaderUrl;
    public String uploaderAvatar;
    public int videos;
    public List<ContentItem> relatedStreams;
}
