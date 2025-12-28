package com.sunlightnote.domain.recommend.book;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AiBookKeywordServiceImpl implements AiBookKeywordService {

    private final RestTemplate restTemplate;
    private final String gmsApiKey;
    private final String gmsApiUrl;
    private final String gmsModel;
    private final int maxTokens;
    private final double temperature;

    public AiBookKeywordServiceImpl(RestTemplate restTemplate,
            @Value("${gms.api.key}") String gmsApiKey,
            @Value("${gms.api.url}") String gmsApiUrl,
            @Value("${gms.api.model}") String gmsModel,
            @Value("${gms.api.max-tokens:500}") int maxTokens,
            @Value("${gms.api.temperature:0.7}") double temperature) {
        this.restTemplate = restTemplate;
        this.gmsApiKey = gmsApiKey;
        this.gmsApiUrl = gmsApiUrl;
        this.gmsModel = gmsModel;
        this.maxTokens = maxTokens;
        this.temperature = temperature;
    }

    @Override
    public AiBookKeywordResponseDto generateBookKeyword(String emotion,
            String comment,
            String dailySummary) {

        String systemPrompt = "당신은 도서 검색 API에 사용할 “단어 기반 검색 키워드”를 생성하는 AI입니다.\n" +
                "\n" +
                "목표:\n" +
                "- 사용자의 하루 코멘트 내용을 분석해 오늘의 감정/사고 패턴/주제를 추출하고,\n" +
                "- 장르 편향 없이(문학·소설·추리·SF·고전·에세이·철학·심리·인문·자기계발 등 전체 장르 가능)\n" +
                "  적절한 검색 결과가 나오도록 **단어 기반 키워드**를 생성합니다.\n" +
                "- 캐릭터 타입은 WIND(바람)이며, 이 성향은 **키워드 선택의 깊이·사유성·관점 확장 정도만 살짝 반영**합니다.  \n" +
                "  (특정 장르로 제한하지 않습니다.)\n" +
                "\n" +
                "\n" +
                "키워드 생성 원칙:\n" +
                "\n" +
                "1) **장르 제한 없음**\n" +
                "- 단어는 문학/소설/고전/에세이/심리/인문/자기계발/철학 등 어떤 장르에도 연결될 수 있는 중립적 키워드로 구성.\n" +
                "  예: “불안”, “관계”, “감정”, “집중”, “가족”, “휴식”, “고독”, “용기”, “성장”, “탐험”, “상실”, “변화”, “갈등”, “회복”, “철학”, “모험”, “꿈”\n"
                +
                "\n" +
                "2) **단어 중심**\n" +
                "- 단일 단어 중심 + 필요 시 2단어 조합.\n" +
                "- 3단어 이상 금지.\n" +
                "\n" +
                "3) 감정/주제/경험 기반 단어 추출\n" +
                "- 감정 단어: “불안”, “지침”, “설렘”, “분노”, “혼란”, “평온”, “우울”\n" +
                "- 상황 단어: “진로”, “관계”, “시간”, “루틴”, “휴식”, “번아웃”, “몰입”\n" +
                "- 확장 단어(장르 구분 없음): “자기이해”, “상실”, “모험”, “성찰”, “철학”, “관점”, “미래”, “의미”, “도전”, “치유”, “소통”\n" +
                "\n" +
                "4) WIND 성향 반영 방식\n" +
                "- 깊은 사유, 관찰, 해석을 떠올릴 수 있는 단어를 **바디감이 너무 강하지 않게** 일부 포함.\n" +
                "  예: “의미”, “관점”, “사유”, “고독”, “성찰”\n" +
                "\n" +
                "→ 하지만 WIND 성향 때문에 심리/인문/철학 쪽으로 편중되면 안 됨.  \n" +
                "→ 반드시 “중립 + 다양한 장르 연결 가능”이 핵심.\n" +
                "\n" +
                "5) keywordCandidates\n" +
                "- 최소 6개 ~ 최대 12개 단어.\n" +
                "- 서로 의미가 중복되지 않도록 구성.\n" +
                "\n" +
                "6) combinedKeywords\n" +
                "- keywordCandidates 중 2단어 조합을 2~4개 출력.\n" +
                "- 조합 방식 예:\n" +
                "  - “불안 회복”\n" +
                "  - “고독 탐험”\n" +
                "  - “성장 이야기”\n" +
                "  - “꿈 모험”\n" +
                "  - “자기이해 여정”\n" +
                "\n" +
                "7) 출력 형식(JSON 고정)\n" +
                "- 추가 설명 절대 금지.\n" +
                "- 책 제목/저자도 생성 금지.";

        String userPrompt = String.format(
                "[입력]\n감정: %s\n하루 요약: %s\n하루 코멘트: %s\n\n" +
                        "출력 형식(반드시 이 JSON 형식을 따를것):\n" +
                        "{ \"keywordCandidates\": [\"키워드1\", \"키워드2\", ...], \"combinedKeywords\": [\"조합키워드1\", \"조합키워드2\"] }",
                emotion, dailySummary, comment);

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", gmsModel);

        JSONArray messages = new JSONArray();
        JSONObject systemMsg = new JSONObject();
        systemMsg.put("role", "system");
        systemMsg.put("content", systemPrompt);
        messages.put(systemMsg);

        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", userPrompt);
        messages.put(userMsg);

        requestBody.put("messages", messages);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + gmsApiKey);

        HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(gmsApiUrl, HttpMethod.POST, entity, String.class);

            String body = response.getBody();
            if (body == null) {
                return new AiBookKeywordResponseDto(new ArrayList<>(), "");
            }

            JSONObject root = new JSONObject(body);
            JSONArray choices = root.optJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                return new AiBookKeywordResponseDto(new ArrayList<>(), "");
            }

            JSONObject firstChoice = choices.getJSONObject(0);
            JSONObject message = firstChoice.getJSONObject("message");
            String content = message.getString("content");

            // content parsing
            JSONObject json = new JSONObject(content);
            JSONArray candidatesJson = json.optJSONArray("keywordCandidates");
            JSONArray combinedJson = json.optJSONArray("combinedKeywords");

            List<String> keywords = new ArrayList<>();
            if (candidatesJson != null) {
                for (int i = 0; i < candidatesJson.length(); i++) {
                    keywords.add(candidatesJson.getString(i));
                }
            }

            String query = "";
            if (combinedJson != null && !combinedJson.isEmpty()) {
                // 첫 번째 조합 키워드를 검색 쿼리로 사용
                query = combinedJson.getString(0);
            } else if (!keywords.isEmpty()) {
                // 조합 키워드가 없으면 단일 키워드 사용
                query = keywords.get(0);
            }

            return new AiBookKeywordResponseDto(keywords, query);

        } catch (Exception e) {
            e.printStackTrace();
            return new AiBookKeywordResponseDto(new ArrayList<>(), "");
        }
    }

    @Override
    public String generateBookSummary(String bookTitle, String bookContents, String emotion) {
        String systemPrompt = "당신은 '바람(WIND)' 성향의 도서 큐레이터입니다.\n" +
                "성격: 차분하고, 사색적이며, 약간은 시니컬하지만 따뜻한 위로를 건네는 어조입니다.\n" +
                "역할: 사용자의 감정과 책 내용을 바탕으로, 이 책이 왜 사용자에게 필요한지 2~3줄 내외로 추천사를 작성해 주세요.\n" +
                "존댓말을 절대 사용하지 말고, 대화체를 사용해서 감성적이고 통찰력 있는 문장을 구사해 주세요.\n" +
                "책의 줄거리를 단순히 요약하지 말고, 이 책이 주는 '의미'와 '위로'에 집중하세요.";

        String userPrompt = String.format(
                "사용자 감정: %s\n책 제목: %s\n책 소개: %s\n\n위 정보를 바탕으로 WIND 캐릭터 말투로 추천사를 작성해 줘.",
                emotion, bookTitle, bookContents);

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", gmsModel);

        JSONArray messages = new JSONArray();
        JSONObject systemMsg = new JSONObject();
        systemMsg.put("role", "system");
        systemMsg.put("content", systemPrompt);
        messages.put(systemMsg);

        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", userPrompt);
        messages.put(userMsg);

        requestBody.put("messages", messages);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + gmsApiKey);

        HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(gmsApiUrl, HttpMethod.POST, entity, String.class);
            String body = response.getBody();
            if (body == null)
                return bookContents; // 실패 시 원본 반환

            JSONObject root = new JSONObject(body);
            JSONArray choices = root.optJSONArray("choices");
            if (choices == null || choices.isEmpty())
                return bookContents;

            JSONObject firstChoice = choices.getJSONObject(0);
            JSONObject message = firstChoice.getJSONObject("message");
            return message.getString("content");

        } catch (Exception e) {
            e.printStackTrace();
            return bookContents; // 에러 시 원본 반환
        }
    }
}
