package org.example.registry;

import org.example.models.BackendNode;
import org.example.models.ServerStatus;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServiceRegistry {

    //for updates and lookups
    private final Map<String, BackendNode> registry = new ConcurrentHashMap<>();

    // for reads
    private volatile List<BackendNode> nodes= Collections.emptyList();

    public void registerBackendNode(BackendNode backendNode) {
        if(backendNode == null) {
            return;
        }
        registry.put(backendNode.getId(), backendNode);
        refreshCache();
    }

    public void deregisterBackendNode(String backendNodeId) {
        registry.remove(backendNodeId);
        refreshCache();
    }

    public void  updateNodeStatus(String backendNodeId, ServerStatus serverStatus) {
        BackendNode currentNode = registry.get(backendNodeId);
        if(currentNode != null && currentNode.getStatus()!=serverStatus ){
            currentNode.setStatus(serverStatus);
            refreshCache();

        }
    }

    public List<BackendNode> getHealthyNodes(){
        return nodes;
    }

    public List<BackendNode> getAllNodes(){
        return List.copyOf(registry.values());
    }

    private synchronized void refreshCache(){
        this.nodes= registry.values().stream().filter(node -> node.getStatus()== ServerStatus.ALIVE).toList();
    }


}
