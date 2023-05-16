package main.services;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import main.dto.StreamMapper;
import main.models.*;
import org.schabi.newpipe.extractor.ListExtractor;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.Page;
import org.schabi.newpipe.extractor.channel.ChannelInfo;
import org.schabi.newpipe.extractor.exceptions.ExtractionException;
import org.schabi.newpipe.extractor.exceptions.GeographicRestrictionException;
import org.schabi.newpipe.extractor.linkhandler.ListLinkHandler;
import org.schabi.newpipe.extractor.localization.ContentCountry;
import org.schabi.newpipe.extractor.localization.Localization;
import org.schabi.newpipe.extractor.playlist.PlaylistInfo;
import org.schabi.newpipe.extractor.stream.StreamInfo;
import org.schabi.newpipe.extractor.stream.StreamInfoItem;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

import static main.dto.StreamMapper.collectRelatedItems;

@RequiredArgsConstructor
@Service
public class YoutubeHandlerService {
    private final PipeDownloader pipeDownloader;
    private final StreamMapper streamMapper;

    public static final ObjectMapper mapper = JsonMapper.builder()
            .addMixIn(Page.class, PageMixin.class)
            .addMixIn(ListLinkHandler.class, ListLinkHandlerMixin.class)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .build();

    public Stream streamExtractor(String videoId) {
        //first we need to set the Downloader, so NewPipe knows how to get the files
        NewPipe.init(pipeDownloader);

        try {
            return streamMapper.apply(StreamInfo.getInfo("https://www.youtube.com/watch?v=" + videoId));
        } catch (Exception e) {
            if (e instanceof GeographicRestrictionException) {
                return null;
            }
            throw new RuntimeException(e);
        }
    }

    public Channel channelExtractor(String channelPath) {
        //first we need to set the Downloader, so NewPipe knows how to get the files
        NewPipe.init(pipeDownloader, new Localization("en", "US"), ContentCountry.DEFAULT);

        try {
            ChannelInfo info = ChannelInfo.getInfo("https://youtube.com/" + channelPath);
            List<ContentItem> relatedStreams = collectRelatedItems(info.getRelatedItems());

            String nextpage = null;
            if (info.hasNextPage()) {
                Page page = info.getNextPage();
                nextpage = mapper.writeValueAsString(page);
//                nextpage = page;
            }

            return Channel.builder()
                    .id(info.getId())
                    .name(info.getName())
                    .avatarUrl((info.getAvatarUrl()))
                    .bannerUrl((info.getBannerUrl()))
                    .description(info.getDescription())
                    .subscriberCount(info.getSubscriberCount())
                    .verified(info.isVerified())
                    .nextPage(nextpage)
                    .relatedStreams(relatedStreams)
                    .build();
        } catch (ExtractionException | IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public StreamPage channelNextPageExtractor(String channelPath, String prevPageStr) {
        NewPipe.init(pipeDownloader, new Localization("en", "US"), ContentCountry.DEFAULT);

        try {
            Page prevPage = mapper.readValue(prevPageStr, Page.class);
            String channelUrl = "https://youtube.com/" + channelPath;
            String channelVideosUrl = channelUrl + "/videos";
            ListExtractor.InfoItemsPage<StreamInfoItem> info =  ChannelInfo.getMoreItems(NewPipe.getService("YouTube"), channelVideosUrl, prevPage);

            List<ContentItem> relatedStreams = collectRelatedItems(info.getItems());

            String nextpage = null;
            if (info.hasNextPage()) {
                Page page = info.getNextPage();
                nextpage = mapper.writeValueAsString(page);
//                nextpage = page;
            }
            return StreamPage.builder()
                    .nextPage(nextpage)
                    .relatedStreams(relatedStreams)
                    .build();
        } catch (ExtractionException | IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public Playlist playlistExtractor(String playlistId) {
        try {
            final PlaylistInfo info = PlaylistInfo.getInfo("https://www.youtube.com/playlist?list=" + playlistId);
            final List<ContentItem> relatedStreams = collectRelatedItems(info.getRelatedItems());

//            String nextpage = null;
//            if (info.hasNextPage()) {
//                Page page = info.getNextPage();
//                nextpage = mapper.writeValueAsString(page);
//            }

            return Playlist.builder()
                    .name(info.getName())
                    .thumbnailUrl((info.getThumbnailUrl()))
                    .bannerUrl((info.getBannerUrl()))
//                    .nextpage(nextpage)
                    .uploader(info.getUploaderName().isEmpty() ? null : info.getUploaderName())
                    .uploaderUrl((info.getUploaderUrl()))
                    .uploaderAvatar((info.getUploaderAvatarUrl()))
                    .videos((int) info.getStreamCount())
                    .relatedStreams(relatedStreams)
                    .build();
        } catch (ExtractionException | IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }

}
