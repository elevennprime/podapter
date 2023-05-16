package main.models;

import lombok.experimental.SuperBuilder;

@SuperBuilder
public class StreamItem extends ContentItem {
    public final String type = "stream";

    public String title, thumbnail, uploaderName, uploaderUrl, uploaderAvatar, uploadedDate, shortDescription;
    public long duration, views, uploaded;
    public boolean uploaderVerified, isShort;
}
