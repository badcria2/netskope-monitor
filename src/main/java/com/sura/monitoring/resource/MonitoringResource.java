package com.sura.monitoring.resource;

import com.sura.monitoring.dto.AlertLevel;
import com.sura.monitoring.dto.EquipmentStatus;
import com.sura.monitoring.dto.MonitoringDashboard;
import com.sura.monitoring.service.MonitoringService;
import org.jboss.logging.Logger;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/api/monitoring")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MonitoringResource {

    private static final Logger LOG = Logger.getLogger(MonitoringResource.class);

    @Inject
    MonitoringService monitoringService;

    @GET
    @Path("/dashboard")
    public Response getDashboard() {
        try {
            MonitoringDashboard dashboard = monitoringService.getCurrentDashboard();
            return Response.ok(dashboard).build();
        } catch (Exception e) {
            LOG.error("Error getting dashboard", e);
            return Response.serverError()
                    .entity("Error retrieving dashboard data")
                    .build();
        }
    }

    @GET
    @Path("/equipments")
    public Response getAllEquipments() {
        try {
            List<EquipmentStatus> equipments = monitoringService.getCurrentDashboard().getEquipments();
            return Response.ok(equipments).build();
        } catch (Exception e) {
            LOG.error("Error getting equipments", e);
            return Response.serverError()
                    .entity("Error retrieving equipment data")
                    .build();
        }
    }

    @GET
    @Path("/equipments/status/{status}")
    public Response getEquipmentsByStatus(@PathParam("status") String status) {
        try {
            List<EquipmentStatus> equipments = monitoringService.getEquipmentsByStatus(status);
            return Response.ok(equipments).build();
        } catch (Exception e) {
            LOG.error("Error getting equipments by status: {}", status, e);
            return Response.serverError()
                    .entity("Error retrieving equipment data by status")
                    .build();
        }
    }

    @GET
    @Path("/equipments/alert-level/{level}")
    public Response getEquipmentsByAlertLevel(@PathParam("level") String level) {
        try {
            AlertLevel alertLevel = AlertLevel.valueOf(level.toUpperCase());
            List<EquipmentStatus> equipments = monitoringService.getEquipmentsByAlertLevel(alertLevel);
            return Response.ok(equipments).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalid alert level: " + level)
                    .build();
        } catch (Exception e) {
            LOG.error("Error getting equipments by alert level: {}", level, e);
            return Response.serverError()
                    .entity("Error retrieving equipment data by alert level")
                    .build();
        }
    }

    @POST
    @Path("/refresh")
    public Response refreshData() {
        try {
            // Force a manual refresh
            List<EquipmentStatus> equipments = monitoringService.fetchEquipmentStatus().getResult();
            return Response.ok()
                    .entity("Data refreshed successfully. Found " + equipments.size() + " equipments")
                    .build();
        } catch (Exception e) {
            LOG.error("Error refreshing data", e);
            return Response.serverError()
                    .entity("Error refreshing equipment data")
                    .build();
        }
    }

    @GET
    @Path("/health")
    public Response getHealthStatus() {
        try {
            MonitoringDashboard dashboard = monitoringService.getCurrentDashboard();
            return Response.ok()
                    .entity("Monitoring service is healthy. Last update: " + dashboard.getLastUpdate())
                    .build();
        } catch (Exception e) {
            LOG.error("Health check failed", e);
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .entity("Monitoring service is not healthy")
                    .build();
        }
    }
}