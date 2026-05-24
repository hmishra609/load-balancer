package org.example.lb;

import org.example.healthcheck.HealthChecker;
import org.example.models.BackendNode;
import org.example.models.Request;
import org.example.models.ServerStatus;
import org.example.registry.ServiceRegistry;
import org.example.strategy.RoutingStrategy;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class LoadBalancer {
    public static final int TIME_IN_SECONDS = 5;
    private final ServiceRegistry serviceRegistry;
    private final RoutingStrategy routingStrategy;
    private final ScheduledExecutorService healthCheckExecutor;

    public LoadBalancer(RoutingStrategy routingStrategy) {
        this.serviceRegistry = new ServiceRegistry();
        this.routingStrategy = routingStrategy;
        this.healthCheckExecutor = Executors.newSingleThreadScheduledExecutor();
        this.healthCheckExecutor.scheduleAtFixedRate(new HealthChecker(this.serviceRegistry), 0, TIME_IN_SECONDS, TimeUnit.SECONDS);
    }

    public void addServer(BackendNode backendNode){
        serviceRegistry.registerBackendNode(backendNode);
    }

    public void removeServer(String backendNodeId){
        serviceRegistry.deregisterBackendNode(backendNodeId);
    }

    public void simulateNodeFailure(String nodeId){
        serviceRegistry.updateNodeStatus(nodeId, ServerStatus.DEAD);
    }

    public BackendNode route(Request request) throws Exception {
        List<BackendNode> availableNodes = serviceRegistry.getHealthyNodes();

        if (availableNodes.isEmpty()) {
            throw new Exception("503: No backend servers available!");
        }

        BackendNode selectedNode = routingStrategy.selectNode(availableNodes, request.getHost());

        // Simulating a connection being added to the server
        selectedNode.getActiveConnections().incrementAndGet();

        return selectedNode;
    }

    public void shutdown() {
        healthCheckExecutor.shutdown();
    }


}
