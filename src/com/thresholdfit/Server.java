package com.thresholdfit;

import com.thresholdfit.algorithm.BinarySearch;
import com.thresholdfit.algorithm.FeasibilityCheck;
import com.thresholdfit.algorithm.LinearSearch;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Run this class, then open http://localhost:8080 */
public class Server {
    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", ex -> send(ex, 200, "text/html", Files.readString(Path.of("web/index.html"))));
        server.createContext("/api/solve", Server::solve);
        server.createContext("/api/benchmark", ex -> send(ex, 200, "application/json", Benchmark.runAll()));
        server.start();
        System.out.println("ThresholdFit running at http://localhost:" + port);
    }

    static void solve(HttpExchange ex) throws IOException {
        try {
            byte[] body = ex.getRequestBody().readNBytes(2_000_000);
            Map<String, String> form = new HashMap<>();
            for (String pair : new String(body, StandardCharsets.UTF_8).split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) form.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8).trim());
            }
            String text = form.getOrDefault("weights", "");
            if (text.isEmpty()) throw new IllegalArgumentException("Manifest is empty");
            String[] parts = text.split("[,\\s]+");
            int[] w = new int[parts.length];
            for (int i = 0; i < parts.length; i++) w[i] = Integer.parseInt(parts[i]);
            int days = Integer.parseInt(form.getOrDefault("days", ""));
            Planner.validate(w, days);

            String lo = form.getOrDefault("lo", ""), hi = form.getOrDefault("hi", "");
            long low = lo.isEmpty() ? Planner.maxWeight(w) : Long.parseLong(lo);
            long high = hi.isEmpty() ? Planner.totalWeight(w) : Long.parseLong(hi);
            if (low < 1 || high < low || high >= Integer.MAX_VALUE)
                throw new IllegalArgumentException("Need 1 <= LO <= HI, below 2147483647");

            BinarySearch.Result r = BinarySearch.search(w, days, (int) low, (int) high);
            // Count naive checks without looping: it stops at the answer, or runs the whole range
            long naive = (r.answer() < 0 ? high : r.answer()) - low + 1;
            String plan = r.answer() < 0 ? "[]"
                    : Planner.schedule(w, r.answer()).toString();
            send(ex, 200, "application/json", "{\"capacity\":" + r.answer() + ",\"binaryChecks\":" + r.checks()
                    + ",\"linearChecks\":" + naive + ",\"plan\":" + plan + "}");
        } catch (NumberFormatException e) {
            send(ex, 400, "application/json", "{\"error\":\"Use whole numbers only\"}");
        } catch (IllegalArgumentException e) {
            send(ex, 400, "application/json", "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    static void send(HttpExchange ex, int status, String type, String body) throws IOException {
        if (ex.getRequestMethod().equals("HEAD")) {
            ex.sendResponseHeaders(status, -1);
            ex.close();
            return;
        }
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (var out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}