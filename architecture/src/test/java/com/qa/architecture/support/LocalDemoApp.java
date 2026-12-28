package com.qa.architecture.support;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight, offline-safe local HTTP server built with the JDK's {@link HttpServer}.
 *
 * <p>Starts once per JVM on an ephemeral loopback port ({@code 127.0.0.1:0}) so parallel scenarios
 * share the same immutable static pages safely, and shuts down automatically via a JVM shutdown
 * hook rather than inside {@code @After} (which would break other scenarios still running in
 * parallel).
 */
public final class LocalDemoApp {

    private static final Map<String, String> ROUTES = Map.of(
            "/", "demo-app/index.html",
            "/index.html", "demo-app/index.html",
            "/dashboard.html", "demo-app/dashboard.html"
    );

    private static HttpServer server;
    private static String baseUrl;

    private LocalDemoApp() {
        // Utility class; prevent instantiation.
    }

    public static synchronized String getBaseUrl() {
        if (server == null) {
            start();
        }
        return baseUrl;
    }

    private static void start() {
        HttpServer created = null;
        ExecutorService executor = null;
        try {
            AtomicInteger workerId = new AtomicInteger(1);
            created = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            created.createContext("/", LocalDemoApp::handleRequest);
            executor = Executors.newFixedThreadPool(4, runnable -> {
                Thread thread = new Thread(runnable, "local-demo-app-" + workerId.getAndIncrement());
                thread.setDaemon(true);
                return thread;
            });
            created.setExecutor(executor);
            created.start();

            String startedUrl = "http://127.0.0.1:" + created.getAddress().getPort();
            final HttpServer serverToStop = created;
            final ExecutorService executorToStop = executor;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                serverToStop.stop(0);
                executorToStop.shutdownNow();
            }, "local-demo-app-shutdown"));

            // Publish static fields only after startup and shutdown-hook registration succeed.
            baseUrl = startedUrl;
            server = created;
        } catch (IOException | RuntimeException ex) {
            if (created != null) {
                created.stop(0);
            }
            if (executor != null) {
                executor.shutdownNow();
            }
            throw new IllegalStateException("Failed to start LocalDemoApp HTTP server", ex);
        }
    }

    private static void handleRequest(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String resourcePath = ROUTES.get(path);

        if (resourcePath == null) {
            byte[] notFound = "404 Not Found".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(404, notFound.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(notFound);
            }
            return;
        }

        byte[] body = readResource(resourcePath);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    private static byte[] readResource(String resourcePath) throws IOException {
        try (InputStream stream = LocalDemoApp.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Missing classpath resource: " + resourcePath);
            }
            return stream.readAllBytes();
        }
    }
}
