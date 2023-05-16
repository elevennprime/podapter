package main.models;

import lombok.experimental.SuperBuilder;

@SuperBuilder
public class ChannelItem extends ContentItem {
    public final String type = "channel";

    public String name;
    public String thumbnail;
    public String description;
    public long subscribers, videos;
    public boolean verified;
}
