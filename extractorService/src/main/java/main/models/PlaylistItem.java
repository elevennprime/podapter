package main.models;

import lombok.experimental.SuperBuilder;

@SuperBuilder
public class PlaylistItem extends ContentItem {

    public final String type = "playlist";

    public String name;
    public String thumbnail;
    public String uploaderName;
    public String uploaderUrl;
    public boolean uploaderVerified;
    public String playlistType;

    public long videos;
}
