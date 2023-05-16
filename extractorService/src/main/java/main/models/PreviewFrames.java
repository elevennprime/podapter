package main.models;

import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class PreviewFrames {
    public List<String> urls;
    public int frameWidth;
    public int frameHeight;
    public int totalCount;
    public int durationPerFrame;
    public int framesPerPageX;
    public int framesPerPageY;
}
