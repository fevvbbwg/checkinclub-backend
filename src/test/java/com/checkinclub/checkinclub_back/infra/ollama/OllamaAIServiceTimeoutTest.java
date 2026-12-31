package com.checkinclub.checkinclub_back.infra.ollama;

import com.checkinclub.checkinclub_back.infra.ai.client.CloudLlmClient;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.net.InetSocketAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class OllamaAIServiceTimeoutTest {

    @Test
    void callAiStopsWaitingWhenOllamaDoesNotRespond() throws Exception {
        var executor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "ollama-timeout-test");
            thread.setDaemon(true);
            return thread;
        });
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        CountDownLatch requestReceived = new CountDownLatch(1);
        server.setExecutor(executor);
        server.createContext("/api/chat", exchange -> {
            requestReceived.countDown();
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });
        server.start();

        try {
            OllamaAIService service = new OllamaAIService(mock(CloudLlmClient.class));
            ReflectionTestUtils.setField(service, "apiUrl",
                    "http://127.0.0.1:" + server.getAddress().getPort() + "/api/chat");
            ReflectionTestUtils.setField(service, "model", "timeout-test-model");
            ReflectionTestUtils.setField(service, "timeoutSeconds", 1L);

            Instant started = Instant.now();
            assertThatThrownBy(() -> service.callAi("test prompt"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("AI 분석 실패");

            assertThat(requestReceived.await(1, TimeUnit.SECONDS)).isTrue();
            assertThat(Duration.between(started, Instant.now())).isLessThan(Duration.ofSeconds(3));
        } finally {
            server.stop(0);
            executor.shutdownNow();
        }
    }
}
