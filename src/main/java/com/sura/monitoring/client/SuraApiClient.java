package com.sura.monitoring.client;

import com.sura.monitoring.dto.ClientStatusResponse;
import com.sura.monitoring.dto.EquipmentStatus;
import jakarta.ws.rs.*;
import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@RegisterRestClient(configKey = "sura-api")
@RegisterClientHeaders(SuraApiHeadersFactory.class)
@Path("/api/v2")
public interface SuraApiClient {

    @GET
    @Path("/events/datasearch/clientstatus")
    @Produces(MediaType.APPLICATION_JSON)
    ClientStatusResponse getClientStatus(
            @HeaderParam("Netskope-Api-Token") String apiToken,
            @QueryParam("query") String query,
            @QueryParam("limit") int limit
    );
}





