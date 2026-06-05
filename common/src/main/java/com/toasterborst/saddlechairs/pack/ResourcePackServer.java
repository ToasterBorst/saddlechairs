package com.toasterborst.saddlechairs.pack;

import com.sun.net.httpserver.HttpServer;
import com.toasterborst.saddlechairs.SaddleChairsConstants;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import java.util.concurrent.Executors;

public final class ResourcePackServer {

    private static final String RESOURCE_PATH = "/saddlechairs-resources.zip";
    private static final UUID PACK_UUID = UUID.nameUUIDFromBytes("saddlechairs-resource-pack".getBytes());

    private HttpServer server;
    private byte[] packBytes;
    private String packHash;
    private int port;

    public void start(int minecraftPort) {
        packBytes = loadPackFromClasspath();
        if (packBytes == null) {
            SaddleChairsConstants.LOGGER.warn("Resource pack zip not found on classpath; pack server disabled");
            return;
        }

        packHash = computeSha1(packBytes);
        port = minecraftPort + 1;

        try {
            server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
            server.createContext("/pack", exchange -> {
                exchange.getResponseHeaders().set("Content-Type", "application/zip");
                exchange.sendResponseHeaders(200, packBytes.length);
                exchange.getResponseBody().write(packBytes);
                exchange.getResponseBody().close();
            });
            server.setExecutor(Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "SaddleChairs-PackServer");
                t.setDaemon(true);
                return t;
            }));
            server.start();
            SaddleChairsConstants.LOGGER.info("Resource pack server started on port {}", port);
        } catch (IOException e) {
            SaddleChairsConstants.LOGGER.error("Failed to start resource pack server on port {}", port, e);
            server = null;
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            SaddleChairsConstants.LOGGER.info("Resource pack server stopped");
        }
    }

    public boolean isRunning() {
        return server != null;
    }

    public String getUrl(String serverIp) {
        String host = (serverIp == null || serverIp.isEmpty()) ? "localhost" : serverIp;
        return "http://" + host + ":" + port + "/pack";
    }

    public String getHash() {
        return packHash;
    }

    public UUID getPackUuid() {
        return PACK_UUID;
    }

    public int getPort() {
        return port;
    }

    private static byte[] loadPackFromClasspath() {
        try (InputStream is = ResourcePackServer.class.getResourceAsStream(RESOURCE_PATH)) {
            if (is == null) return null;
            return is.readAllBytes();
        } catch (IOException e) {
            SaddleChairsConstants.LOGGER.error("Failed to read resource pack from classpath", e);
            return null;
        }
    }

    private static String computeSha1(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] hash = digest.digest(data);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-1 not available", e);
        }
    }
}
