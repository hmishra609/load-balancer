package org.example.strategy;

import org.example.models.BackendNode;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinStrategy implements RoutingStrategy {

    private final AtomicInteger counter = new AtomicInteger(0);

    @Override
    public BackendNode selectNode(List<BackendNode> nodes, String clientIp) {
        int currentIndex = counter.getAndIncrement();
        int targetIndex=Math.abs(currentIndex % nodes.size());
        return nodes.get(targetIndex);
    }

    
}