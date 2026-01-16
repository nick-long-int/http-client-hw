package com.example;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class Main {
    public static void main(String[] args) {

        get();
        post();
        put();
        delete();
        try {
            Thread.sleep(20000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static void get() {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("https://jsonplaceholder.typicode.com/todos"))
            .timeout(Duration.ofSeconds(10L))
            .GET().build();

        CompletableFuture<HttpResponse<String>> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());

        response.whenComplete((rsp, err) -> {
            if (Objects.nonNull(err)) throw new RuntimeException(err);
            ObjectMapper mapper = new ObjectMapper();
            try {
                List<Todo> todos = mapper.readValue(rsp.body(),
                    new TypeReference<>() {
                    });
                System.out.println("AFTER GET");
                System.out.println(rsp.statusCode());
                todos.stream()
                    .limit(5)
                    .map(Todo::toString)
                    .forEach(System.out::println);

            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public static void post() {
        HttpClient client = HttpClient.newHttpClient();

        ObjectMapper mapper = new ObjectMapper();
        Todo body = new Todo();
        body.setTitle("Hello World");
        body.setCompleted(true);
        body.setUserId(1L);

        try {
            String jsonBody = mapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://jsonplaceholder.typicode.com/todos"))
                .setHeader("Content-Type", "application/json")
                .setHeader("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

            CompletableFuture<HttpResponse<String>> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
            response.whenComplete((rsp, err) -> {
                if (Objects.nonNull(err)) throw new RuntimeException(err);
                System.out.println("AFTER POST");
                System.out.println(rsp.statusCode());
                System.out.println(rsp.body());
            });

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static void put(){
        HttpClient client = HttpClient.newHttpClient();

        Todo updatedTodo = new Todo();
        updatedTodo.setUserId(1L);
        updatedTodo.setCompleted(true);
        updatedTodo.setTitle("some title");

        ObjectMapper mapper = new ObjectMapper();
        try {
            String jsonBody = mapper.writeValueAsString(updatedTodo);
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://jsonplaceholder.typicode.com/todos/1"))
                .timeout(Duration.ofSeconds(10L))
                .setHeader("Content-Type", "application/json")
                .setHeader("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

            CompletableFuture<HttpResponse<String>> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
            response.whenComplete((rsp, err) -> {
                if (Objects.nonNull(err)) throw new RuntimeException(err);
                try {
                    Todo responseTodo = mapper.readValue(rsp.body(), new TypeReference<>(){});
                    System.out.println("AFTER PUT");
                    System.out.println(rsp.statusCode());
                    System.out.println(responseTodo.toString());
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static void delete(){
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("https://jsonplaceholder.typicode.com/todos/1"))
            .timeout(Duration.ofSeconds(10L))
            .DELETE()
            .build();

        CompletableFuture<HttpResponse<String>> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        response.whenComplete((rsp, err) -> {
            if (Objects.nonNull(err)) throw new RuntimeException(err);
            System.out.println("AFTER DELETE");
            System.out.println(rsp.statusCode());
            System.out.println(rsp.headers());
        });
    }
}

class Todo {
    private Long userId;
    private Long id;
    private String title;
    private boolean completed;

    public Todo() {
    }

    public Todo(Long userId, Long id, String title, boolean completed) {
        this.userId = userId;
        this.id = id;
        this.title = title;
        this.completed = completed;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    @Override
    public String toString() {
        return "Todo{" +
            "userId=" + userId +
            ", id=" + id +
            ", title='" + title + '\'' +
            ", completed=" + completed +
            '}';
    }
}