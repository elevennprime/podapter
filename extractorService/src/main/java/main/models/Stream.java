package main.models;

import lombok.Builder;

import java.util.List;

@Builder
public class Stream {
    public String title;
    public String description;
    public String  uploadDate;
    public String  uploader;
    public String  uploaderUrl;
    public String  uploaderAvatar;
    public String  thumbnailUrl;
    public String  hls;
    public String  dash;
    public String  category;
    public boolean uploaderVerified;
    public long duration;
    public long  views;
    public long  likes;
    public long  dislikes;
    public long  uploaderSubscriberCount;
    public List<PipedStream> audioStreams, videoStreams;
    public List<ContentItem> relatedStreams;
    public List<Subtitle> subtitles;
    public boolean livestream;

    public List<ChapterSegment> chapters;

    public List<PreviewFrames> previewFrames;
}
