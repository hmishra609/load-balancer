package org.example.strategy;

import org.example.models.BackendNode;

import java.util.List;

public interface RoutingStrategy {


    BackendNode selectNode(List<BackendNode> upNodes, String clientIp);
}


