package com.example.validation.secret;

import com.example.qa.secret.SecretException;
import com.example.qa.secret.SecretManagers;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import static org.junit.jupiter.api.Assertions.*;

@Isolated
class SecretManagerTest {
    @Test
    void retraitParFacadeSurCoffreSimule() throws Exception {
        var requests = new LinkedBlockingQueue<String>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/AIMWebService/api/Accounts", exchange -> {
            try (exchange) {
                String query = exchange.getRequestURI().getRawQuery();
                requests.add(query);
                byte[] body = "{\"Content\":\"fictif-é\"}".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(query.endsWith("refus") ? 403 : 200, body.length);
                exchange.getResponseBody().write(body);
            }
        });
        server.start();
        Map<String, String> previous = new HashMap<>();
        try {
            Map.of("url", "http://127.0.0.1:" + server.getAddress().getPort() + "/AIMWebService/api/Accounts",
                    "safe", "qa", "appId", "test", "folder", "Root").forEach((name, value) -> {
                String key = "qa.cyberark." + name;
                previous.put(key, System.setProperty(key, value));
            });
            var manager = SecretManagers.get();
            assertEquals("fictif-é", manager.getSecret("a &+").value());
            assertEquals("AppID=test&Safe=qa&Folder=Root&Object=a%20%26%2B", requests.poll());
            manager.getSecret("autre", "test");
            assertEquals("AppID=test&Safe=autre&Folder=Root&Object=test", requests.poll());
            var failure = assertThrows(SecretException.class, () -> manager.getSecret("refus"));
            assertTrue(failure.getMessage().contains("403"));
            assertFalse(failure.getMessage().contains("fictif"));
            assertNull(failure.getCause());
        } finally {
            server.stop(0);
            previous.forEach((key, value) -> {
                if (value == null) {
                    System.clearProperty(key);
                } else {
                    System.setProperty(key, value);
                }
            });
        }
    }
}
