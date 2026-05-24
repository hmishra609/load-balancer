package org.example.healthcheck;

import org.example.models.BackendNode;
import org.example.models.ServerStatus;
import org.example.registry.ServiceRegistry;

public class HealthChecker implements Runnable{
    private final ServiceRegistry serviceRegistry;

    public HealthChecker(ServiceRegistry serviceRegistry) {
        this.serviceRegistry = serviceRegistry;
    }
    @Override
    public void run() {

        for (BackendNode node: serviceRegistry.getAllNodes()){
            boolean isHealthy= pingServer(node);
            if (isHealthy && node.getStatus() != ServerStatus.ALIVE){
                System.out.println("HealthCheck: "+ node.getId()+ "recovered");
                serviceRegistry.updateNodeStatus(node.getId(), ServerStatus.ALIVE);
            } else if(!isHealthy && node.getStatus() == ServerStatus.ALIVE){
                System.out.println("HealthCheck: "+ node.getId()+ "died");
                serviceRegistry.updateNodeStatus(node.getId(), ServerStatus.DEAD);
            }
        }
    }

    private boolean pingServer(BackendNode node){
        return true;
    }
}
