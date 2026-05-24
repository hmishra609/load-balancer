package org.example.models;

import java.util.concurrent.atomic.AtomicInteger;

public class BackendNode {
    private final String id;
    private final String ipAddress;
    private final int port;

    private volatile ServerStatus status;

    private final AtomicInteger activeConnections;

    public BackendNode(String id, String ipAddress, int port) {
        this.id = id;
        this.ipAddress = ipAddress;
        this.port = port;
        this.activeConnections = new AtomicInteger(0);
        this.status = ServerStatus.ALIVE;
    }


    public String getId() {
        return id;
    }
    public String getIpAddress() {
        return ipAddress;
    }

    public int getPort() {
        return port;
    }

    public AtomicInteger getActiveConnections() {
        return activeConnections;
    }

    public ServerStatus getStatus() {
        return status;
    }

    public void setStatus(ServerStatus status) {
        this.status = status;
    }

    public String getUrl() {
        return "http://" + ipAddress + ":" + port;
    }

    @Override
    public String toString() {
        return "[" + id + " | " + status + " | Conns: " + activeConnections.get() + "]";
    }


}

