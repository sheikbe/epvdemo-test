package com.epv.epvdemo.service;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
@Service
public class EpvPasswordProvider {

    private final RestTemplate restTemplate;

    public EpvPasswordProvider(@Qualifier("epvRestTemplate") RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getPassword(String appId, String dbName, String address) {
        String url = String.format("https://epv.example.com/api/password?appid=%s&dbname=%s&address=%s",
                appId, dbName, address);

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        return response.getBody();
    }
}
