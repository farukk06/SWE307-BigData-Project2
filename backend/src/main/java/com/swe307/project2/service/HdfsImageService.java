
package com.swe307.project2.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class HdfsImageService {

    private final HttpClient httpClient;

    private final String webhdfsBaseUrl;

    public HdfsImageService(
            @Value("${hdfs.webhdfs.base-url}") String webhdfsBaseUrl
    ) {
        this.webhdfsBaseUrl = webhdfsBaseUrl;

        this.httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public byte[] readImage(String filename) {
        // Only expected JPG filenames are accepted.
        if (filename == null ||
                !filename.matches("[a-zA-Z0-9_-]+\\.jpg")) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Invalid image filename"
            );
        }

        String url = webhdfsBaseUrl
                + "/swe307/personnel/images/"
                + filename
                + "?op=OPEN";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        try {
            HttpResponse<byte[]> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofByteArray()
            );

            if (response.statusCode() == 404) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Image not found in HDFS"
                );
            }

            if (response.statusCode() != 200) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "HDFS returned HTTP " + response.statusCode()
                );
            }

            return response.body();

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Cannot communicate with HDFS",
                    e
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "HDFS request interrupted",
                    e
            );
        }
    }
}
