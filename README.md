# Load Balancer

A lightweight HTTP load balancer implementation in Java that distributes incoming requests across multiple backend servers. The load balancer includes health checking, service registry, and pluggable routing strategies.

## Features

- **Round-Robin Routing**: Distributes requests evenly across available backend servers
- **Health Checking**: Automatically monitors backend server health every 5 seconds
- **Service Registry**: Maintains registered backend nodes and their status
- **Reverse Proxy**: Acts as a reverse proxy, forwarding requests to backend servers
- **Dynamic Server Management**: Add/remove backend servers at runtime
- **Multi-threaded**: Handles up to 200 concurrent connections

## Architecture

### Core Components

- **LoadBalancer**: Main orchestrator that manages routing strategy, service registry, and health checks
- **LoadBalancerServer**: HTTP server that listens for incoming requests and proxies them
- **RoutingStrategy**: Pluggable interface for request routing algorithms
- **ServiceRegistry**: Maintains the registry of backend servers and their health status
- **HealthChecker**: Periodically checks backend server availability
- **ReverseProxyHandler**: HTTP handler that forwards requests to selected backends

### Project Structure

```
src/main/java/org/example/
├── NetworkedLoadBalancerDemo.java    # Demo entry point
├── handler/
│   └── ReverseProxyHandler.java      # HTTP request handler
├── healthcheck/
│   └── HealthChecker.java            # Health monitoring
├── lb/
│   └── LoadBalancer.java             # Core load balancer logic
├── models/
│   ├── BackendNode.java              # Backend server representation
│   ├── Request.java                  # HTTP request model
│   └── ServerStatus.java             # Server status enum
├── registry/
│   └── ServiceRegistry.java          # Service registry management
├── server/
│   ├── DummyBackend.java             # Example backend server
│   └── LoadBalancerServer.java       # Load balancer HTTP server
└── strategy/
    ├── RoutingStrategy.java          # Routing strategy interface
    ├── RoundRobinStrategy.java       # Round-robin implementation
    └── LeastConnectionStrategy.java  # Least connection implementation
```

## Getting Started

### Prerequisites

- Java 16+
- Maven 3.6+

### Build

```bash
mvn clean package
```

This creates an executable JAR at `target/load-balancer.jar`.

### Run

```bash
java -jar target/load-balancer.jar
```

The application will:
1. Start 3 dummy backend servers on ports 8081, 8082, and 8083
2. Initialize the load balancer with Round-Robin routing strategy on port 9000
3. Begin health checks every 5 seconds

### Test

Once running, send requests to the load balancer:

```bash
curl http://localhost:9000/
```

Each request will be routed to a different backend server in round-robin fashion.

## Usage

### Starting the Load Balancer Programmatically

```java
// Create a load balancer with Round-Robin strategy
LoadBalancer loadBalancer = new LoadBalancer(new RoundRobinStrategy());

// Register backend servers
loadBalancer.addServer(new BackendNode("server-1", "127.0.0.1", 8081));
loadBalancer.addServer(new BackendNode("server-2", "127.0.0.1", 8082));

// Start the HTTP server on port 9000
LoadBalancerServer server = new LoadBalancerServer(9000, loadBalancer);
server.start();
```

### Switching Routing Strategy

```java
// Use Least Connection strategy instead
LoadBalancer loadBalancer = new LoadBalancer(new LeastConnectionStrategy());
```

### Dynamic Server Management

```java
// Add a new server at runtime
loadBalancer.addServer(new BackendNode("server-4", "127.0.0.1", 8084));

// Remove a server
loadBalancer.removeServer("server-1");

// Simulate server failure
loadBalancer.simulateNodeFailure("server-2");
```

## Routing Strategies

### Round-Robin
Distributes requests equally across all healthy backends in a circular fashion.

### Least Connection
Routes requests to the backend with the fewest active connections.

## Health Checking

The load balancer performs health checks every 5 seconds on all registered backend servers. Servers that fail health checks are automatically marked as unavailable and excluded from routing until they recover.

## Configuration

- **Load Balancer Port**: 9000 (configurable via `LoadBalancerServer` constructor)
- **Backend Ports**: 8081, 8082, 8083 (configurable in demo)
- **Health Check Interval**: 5 seconds (defined in `LoadBalancer.TIME_IN_SECONDS`)
- **Thread Pool Size**: 200 concurrent connections

## Technologies

- **Java 16**: Core language
- **HttpServer**: Built-in Java HTTP server API
- **Maven**: Build tool
- **Concurrency Utilities**: `AtomicInteger`, `ScheduledExecutorService`

## Future Enhancements

- [ ] IP Hash routing strategy
- [ ] Configurable health check intervals
- [ ] Load balancer metrics and monitoring
- [ ] HTTPS support
- [ ] Configuration file support (YAML/JSON)
- [ ] Graceful shutdown handling

## License

MIT

