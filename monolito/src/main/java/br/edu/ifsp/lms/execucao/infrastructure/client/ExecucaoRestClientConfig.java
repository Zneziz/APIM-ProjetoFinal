package br.edu.ifsp.lms.execucao.infrastructure.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class ExecucaoRestClientConfig {

    @Bean
    public RestClient execucaoRestClient(
            RestClient.Builder builder,
            @Value("${lms.execucao.base-url:http://localhost:8081}") String baseUrl,
            @Value("${lms.execucao.connect-timeout-ms:3000}") long connectTimeoutMs,
            @Value("${lms.execucao.read-timeout-ms:5000}") long readTimeoutMs
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
