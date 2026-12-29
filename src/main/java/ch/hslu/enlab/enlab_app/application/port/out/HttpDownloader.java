package ch.hslu.enlab.enlab_app.application.port.out;

public interface HttpDownloader {
    byte[] download(String url) throws Exception;
}