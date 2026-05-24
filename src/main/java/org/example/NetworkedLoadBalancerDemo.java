package org.example;

import org.example.lb.LoadBalancer;
import org.example.models.BackendNode;
import org.example.server.DummyBackend;
import org.example.server.LoadBalancerServer;
import org.example.strategy.RoundRobinStrategy;

public class NetworkedLoadBalancerDemo {
    public static void main(String[] args) throws Exception {
        // 1. Start 3 Dummy Backend Servers on ports 8081, 8082, 8083
        DummyBackend.startServer("server-1", 8081);
        DummyBackend.startServer("server-2", 8082);
        DummyBackend.startServer("server-3", 8083);

        // 2. Initialize our Load Balancer logic with Round Robin
        LoadBalancer lbLogic = new LoadBalancer(new RoundRobinStrategy());
        
        // Register the backends (using localhost since it's all on your machine)
        lbLogic.addServer(new BackendNode("server-1", "127.0.0.1", 8081));
        lbLogic.addServer(new BackendNode("server-2", "127.0.0.1", 8082));
        lbLogic.addServer(new BackendNode("server-3", "127.0.0.1", 8083));

        // 3. Start the actual Load Balancer Network Server on port 8080
        LoadBalancerServer lbServer = new LoadBalancerServer(9000, lbLogic);
        lbServer.start();
        
        System.out.println("\nTry opening your browser or running curl:");
        System.out.println("curl http://localhost:9000/");
    }
}