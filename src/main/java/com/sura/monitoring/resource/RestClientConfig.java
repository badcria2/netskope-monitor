package com.sura.monitoring.resource;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.RestClientBuilder;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import java.net.URI;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class RestClientConfig {

    @ConfigProperty(name = "api.sura.base-url")
    String suraBaseUrl;

    @ConfigProperty(name = "teams.webhook.url")
    String teamsWebhookUrl;

    @Produces
    @ApplicationScoped
    public RestClientBuilder createSuraRestClient() {
        return RestClientBuilder.newBuilder()
                .baseUri(URI.create(suraBaseUrl))
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS);
    }

    @Produces
    @ApplicationScoped
    public RestClientBuilder createTeamsRestClient() {
        return RestClientBuilder.newBuilder()
                .baseUri(URI.create(teamsWebhookUrl))
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS);
    }
}