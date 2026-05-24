package org.example.server;

import com.sun.net.httpserver.HttpServer;
import org.example.handler.ReverseProxyHandler;
import org.example.lb.LoadBalancer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class LoadBalancerServer {
    private final LoadBalancer loadBalancer;
    private final HttpServer server;

    public LoadBalancerServer(int port, LoadBalancer loadBalancer) throws IOException {
        this.loadBalancer = loadBalancer;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);


        this.server.createContext("/",new ReverseProxyHandler(loadBalancer));
        this.server.setExecutor(Executors.newFixedThreadPool(200));
    }

    public void start(){
        server.start();
        System.out.println("Server started on port " + server.getAddress().getPort());
    }

    public void stop(){
        server.stop(0);
        loadBalancer.shutdown();
        System.out.println("Server stopped.");
    }



}
