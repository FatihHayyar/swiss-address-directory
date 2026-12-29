package ch.hslu.enlab.enlab_app.adapter.out.http;

import ch.hslu.enlab.enlab_app.application.port.out.HttpDownloader;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class RestTemplateDownloader implements HttpDownloader {

    private final RestTemplate restTemplate;

    public RestTemplateDownloader(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public byte[] download(String url) {
        return restTemplate.getForObject(url, byte[].class);
    }
}