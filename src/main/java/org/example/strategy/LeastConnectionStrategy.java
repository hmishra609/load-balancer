package org.example.strategy;

import org.example.models.BackendNode;

import java.util.List;

public class LeastConnectionStrategy implements RoutingStrategy{

    @Override
    public BackendNode selectNode(List<BackendNode> upNodes, String clientIp) {
        BackendNode selectedNode = upNodes.get(0);
        int minConnections = selectedNode.getActiveConnections().get();

        for (int i = 1; i < upNodes.size(); i++) {
            BackendNode currentNode = upNodes.get(i);
            int currentConnections = currentNode.getActiveConnections().get();

            if (currentConnections < minConnections) {
                minConnections = currentConnections;
                selectedNode = currentNode;
            }
        }
        return selectedNode;
    }
}
