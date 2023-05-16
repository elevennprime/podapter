package main.models;

import lombok.Builder;

@Builder
public class PipedStream {
    public String url;
    public String  format;
    public String  quality;
    public String  mimeType;
    public String  codec;
    public String  audioTrackId;
    public String  audioTrackName;
    public String  audioTrackType;
    public String  audioTrackLocale;
    public boolean videoOnly;
    public int bitrate;
    public int  initStart;
    public int  initEnd;
    public int  indexStart;
    public int  indexEnd;
    public int  width;
    public int  height;
    public int  fps;
    public long contentLength;
}
