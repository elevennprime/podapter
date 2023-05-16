package main.services;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.schabi.newpipe.extractor.downloader.Downloader;
import org.schabi.newpipe.extractor.downloader.Request;
import org.schabi.newpipe.extractor.downloader.Response;
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class PipeDownloader extends Downloader {
    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; WOW64; rv:68.0) Gecko/20100101 Firefox/68.0";
    private static final int TOO_MANY_REQUESTS = 429;
    private final RestTemplate restTemplate;


    @Override
    public Response execute(@NonNull Request request) throws IOException, ReCaptchaException {
        String httpMethod = request.httpMethod();
        String url = request.url();
        Map<String, List<String>> headers = request.headers();
        byte[] dataToSend = request.dataToSend();
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("User-Agent", USER_AGENT);
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            String headerName = entry.getKey();
            List<String> headerValueList = entry.getValue();
            for (String value : headerValueList) {
                if (value != null) {
                    httpHeaders.add(headerName, value);
                }
            }
        }
        HttpEntity<byte[]> httpEntity = new HttpEntity<>(dataToSend, httpHeaders);
        ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.valueOf(httpMethod), httpEntity, String.class);
        HttpStatus statusCode = (HttpStatus) responseEntity.getStatusCode();
        if (statusCode == HttpStatus.TOO_MANY_REQUESTS) {
            throw new ReCaptchaException("reCaptcha Challenge requested", url);
        }
        String responseBodyToReturn = responseEntity.getBody();
        HttpHeaders responseHeaders = responseEntity.getHeaders();
        String latestUrl = url;
        return new Response(
                statusCode.value(), statusCode.getReasonPhrase(), responseHeaders,
                responseBodyToReturn, latestUrl
        );
    }
}
