package com.epv.epvdemo.configuration;
    
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
    
    import javax.net.ssl.SSLContext;
@Configuration
public class EpvRestTemplateConfig {

    @Bean
    public RestTemplate epvRestTemplate(SSLContext sslContext) {
        CloseableHttpClient httpClient = HttpClients.createSystem();
        HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);
        requestFactory.setConnectTimeout(5000);
        requestFactory.setConnectionRequestTimeout(5000);

        return new RestTemplate(requestFactory);
    }
}

