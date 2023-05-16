package main.controllers;

import lombok.RequiredArgsConstructor;
import main.models.Channel;
import main.models.Playlist;
import main.models.Stream;
import main.models.StreamPage;
import main.services.YoutubeHandlerService;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/extractor")
public class ExtractorController {
    private final YoutubeHandlerService youtubeHandlerService;

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello, world!";
    }

    @GetMapping("/streams/{videoId}")
    public Stream con(@PathVariable String videoId) {
        return youtubeHandlerService.streamExtractor(videoId);
    }

    @GetMapping("/channel/{channelId}")
    public Channel channelById(@PathVariable String channelId) {
        return youtubeHandlerService.channelExtractor("channel/" + channelId);
    }

    @GetMapping("/@/{handle}")
    public Channel channelByHandle(@PathVariable String handle) {
        return youtubeHandlerService.channelExtractor("@" + handle);
    }

    @GetMapping("/c/{name}")
    public Channel channelByName(@PathVariable String name) {
        return youtubeHandlerService.channelExtractor("c/" + name);
    }

    @GetMapping("/nextPage/channel/{channelId}")
    public StreamPage channelNextPageById(@PathVariable String channelId, @RequestBody String prevPage) {
        return youtubeHandlerService.channelNextPageExtractor("channel/" + channelId, prevPage);
    }

    @GetMapping("/playlists/{playlistId}")
    public Playlist playlistById(@PathVariable String playlistId) {
        return youtubeHandlerService.playlistExtractor(playlistId);
    }
}
