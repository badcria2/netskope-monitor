package com.sura.monitoring.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;

@RegisterRestClient(configKey = "teams-webhook")
@Path("/")
public interface TeamsWebhookClient {

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    void sendNotification(TeamsNotification notification);
}