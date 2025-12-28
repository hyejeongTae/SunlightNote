package com.sunlightnote.external.ai;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunlightnote.global.exception.ExternalApiException;

@Component
public class GmsOpenAiClient {

        private static final Logger logger = LoggerFactory.getLogger(GmsOpenAiClient.class);

        private final String gmsApiKey;
        private final String gmsApiUrl;
        private final ObjectMapper objectMapper;

        @Autowired
        public GmsOpenAiClient(@Value("${gms.api.key}") String gmsApiKey,
                        @Value("${gms.api.url}") String gmsApiUrl,
                        ObjectMapper objectMapper) {
                this.gmsApiKey = gmsApiKey;
                this.gmsApiUrl = gmsApiUrl;
                this.objectMapper = objectMapper;
        }

        public ChatCompletionResponse callChatCompletions(ChatCompletionRequest request) {
                logger.info("[AI API 호출 시작 (CURL)] model: {}, maxTokens: {}, temperature: {}",
                                request.getModel(), request.getMaxTokens(), request.getTemperature());

                File tempFile = null;
                try {
                        // 1. 요청 본문을 임시 파일로 저장 (Windows CMD 길이 제한 회피)
                        String requestJson = objectMapper.writeValueAsString(request);
                        tempFile = File.createTempFile("gms_request_", ".json");
                        try (FileWriter writer = new FileWriter(tempFile, StandardCharsets.UTF_8)) {
                                writer.write(requestJson);
                        }
                        logger.debug("[요청 본문 파일 생성]: {}", tempFile.getAbsolutePath());

                        // 2. curl 명령어 구성
                        // Windows에서는 curl이 기본적으로 설치되어 있음 (Windows 10 build 1803+)
                        ProcessBuilder pb = new ProcessBuilder(
                                        "curl",
                                        "-X", "POST",
                                        gmsApiUrl,
                                        "-H", "Content-Type: application/json",
                                        "-H", "Authorization: Bearer " + gmsApiKey,
                                        "-d", "@" + tempFile.getAbsolutePath(),
                                        "-s" // silent mode (진행률 표시 숨김)
                        );

                        // 3. 명령어 실행
                        Process process = pb.start();

                        // 4. 응답 읽기
                        String responseJson;
                        try (BufferedReader reader = new BufferedReader(
                                        new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                                responseJson = reader.lines().collect(Collectors.joining("\n"));
                        }

                        // 5. 에러 스트림 읽기 (디버깅용)
                        String errorOutput;
                        try (BufferedReader reader = new BufferedReader(
                                        new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                                errorOutput = reader.lines().collect(Collectors.joining("\n"));
                        }

                        int exitCode = process.waitFor();

                        if (exitCode != 0 || responseJson.trim().isEmpty()) {
                                logger.error("[CURL 실행 실패] ExitCode: {}, Error: {}", exitCode, errorOutput);
                                // 응답이 비어있고 에러 메시지가 있다면 에러로 간주
                                if (responseJson.trim().isEmpty()) {
                                        throw new ExternalApiException("GMS_CURL_FAILED",
                                                        new RuntimeException("CURL Error: " + errorOutput));
                                }
                        }

                        // 6. 응답 파싱
                        logger.info("[AI API 호출 성공 (CURL)] 응답 길이: {}", responseJson.length());
                        logger.debug("[응답 데이터]: {}", responseJson);

                        // 만약 응답이 HTML 에러 페이지라면 (Cloudflare 등)
                        if (responseJson.trim().startsWith("<")) {
                                logger.error("[AI API 응답 오류] HTML 응답 수신 (Cloudflare 차단 의심): {}", responseJson);
                                throw new ExternalApiException("GMS_BLOCKED_BY_WAF",
                                                new RuntimeException("HTML Response received"));
                        }

                        return objectMapper.readValue(responseJson, ChatCompletionResponse.class);

                } catch (Exception e) {
                        logger.error("[AI API 호출 중 예외 발생]", e);
                        throw new ExternalApiException("GMS_API_ERROR", e);
                } finally {
                        // 7. 임시 파일 삭제
                        if (tempFile != null && tempFile.exists()) {
                                try {
                                        Files.delete(tempFile.toPath());
                                } catch (Exception e) {
                                        logger.warn("[임시 파일 삭제 실패]: {}", e.getMessage());
                                }
                        }
                }
        }

        public ChatCompletionResponse callWithMessages(String model,
                        Integer maxTokens,
                        Double temperature,
                        String systemContent,
                        String userContent) {

                ChatCompletionMessage systemMessage = new ChatCompletionMessage("system", systemContent);
                ChatCompletionMessage userMessage = new ChatCompletionMessage("user", userContent);

                ChatCompletionRequest request = new ChatCompletionRequest(
                                model,
                                maxTokens,
                                temperature,
                                List.of(systemMessage, userMessage));

                return callChatCompletions(request);
        }

        public String extractContent(ChatCompletionResponse response) {
                if (response == null) {
                        logger.warn("Response is null");
                        return null;
                }

                if (response.getChoices() == null || response.getChoices().isEmpty()) {
                        logger.warn("No choices in response");
                        return null;
                }

                ChatCompletionResponse.Choice firstChoice = response.getChoices().get(0);
                if (firstChoice.getMessage() == null) {
                        logger.warn("No message in first choice");
                        return null;
                }

                return firstChoice.getMessage().getContent();
        }
}
