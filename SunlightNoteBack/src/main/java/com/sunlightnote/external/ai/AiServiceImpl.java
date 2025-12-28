package com.sunlightnote.external.ai;

import com.sunlightnote.domain.monthlysummary.MonthlySummaryModel;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.sunlightnote.domain.dailylog.DailyLogModel;

/**
 * AI 서비스 구현체
 * GMS GPT API를 활용하여 DailyLog 기반 텍스트 생성
 */
@Service
public class AiServiceImpl implements AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiServiceImpl.class);

    private final GmsOpenAiClient gmsOpenAiClient;
    private final String model;
    private final Integer maxTokens;
    private final Double temperature;

    @Autowired
    public AiServiceImpl(
            GmsOpenAiClient gmsOpenAiClient,
            @Value("${gms.api.model:gpt-4o-mini}") String model,
            @Value("${gms.api.max-tokens:500}") Integer maxTokens,
            @Value("${gms.api.temperature:0.7}") Double temperature) {
        this.gmsOpenAiClient = gmsOpenAiClient;
        this.model = model;
        this.maxTokens = maxTokens;
        this.temperature = temperature;
    }

    @Override
    public String generateCommentShort(DailyLogModel dailyLog, String characterType) {
        try {
            // JSON 응답에서 commentShort 추출
            String jsonResponse = generateAnalysis(dailyLog, characterType);
            return extractCommentShort(jsonResponse);

        } catch (Exception e) {
            logger.error("Failed to generate commentShort for userId: {}",
                    dailyLog.getUserId(), e);
            return getDefaultCommentShort();
        }
    }

    @Override
    public String generateDailySummary(DailyLogModel dailyLog, String characterType) {
        try {
            // JSON 응답에서 dailySummary 추출
            String jsonResponse = generateAnalysis(dailyLog, characterType);
            return extractDailySummary(jsonResponse);

        } catch (Exception e) {
            logger.error("Failed to generate dailySummary for userId: {}",
                    dailyLog.getUserId(), e);
            return getDefaultDailySummary();
        }
    }

    /**
     * DailyLog 데이터를 분석하여 commentShort와 dailySummary를 JSON 형식으로 생성
     *
     * @param dailyLog      분석할 DailyLog 데이터
     * @param characterType 캐릭터 타입
     * @return JSON 형식의 분석 결과 (commentShort: 중립적 한줄요약, dailySummary: 캐릭터 코멘트 포함)
     */
    private String generateAnalysis(DailyLogModel dailyLog, String characterType) {
        CharacterToneType toneType = CharacterToneType.fromString(characterType);

        // 공통 베이스 프롬프트 + 캐릭터별 프롬프트 결합
        String systemPrompt = AiPromptTemplate.buildSystemPrompt(toneType);

        // 사용자 데이터를 JSON 형식으로 구성
        String userPrompt = buildUserPromptJson(dailyLog, characterType);

        logger.info("[AI 분석 생성 시작] userId: {}, characterType: {}, model: {}",
                dailyLog.getUserId(), characterType, model);
        logger.debug("[System Prompt (처음 200자)]: {}",
                systemPrompt.length() > 200 ? systemPrompt.substring(0, 200) + "..." : systemPrompt);
        logger.info("[User Prompt]: {}", userPrompt);

        try {
            // GPT API 호출
            ChatCompletionResponse response = gmsOpenAiClient.callWithMessages(
                    model, maxTokens, temperature, systemPrompt, userPrompt);

            // 응답에서 content 추출
            String content = gmsOpenAiClient.extractContent(response);

            if (content != null && !content.isEmpty()) {
                logger.info("[AI 분석 생성 성공] content: {}", content);
                return content;
            } else {
                logger.warn("[AI 분석 생성 실패] 응답 content가 비어있음. 기본값 반환");
                return getDefaultJsonResponse();
            }
        } catch (Exception e) {
            logger.error("[AI 분석 생성 중 예외 발생] userId: {}, 에러: {}",
                    dailyLog.getUserId(), e.getMessage(), e);
            return getDefaultJsonResponse();
        }
    }

    /**
     * DailyLog 데이터를 JSON 형식 사용자 프롬프트로 구성
     */
    private String buildUserPromptJson(DailyLogModel dailyLog, String characterType) {
        JSONObject data = new JSONObject();

        // 필드별로 값이 있을 때만 추가
        if (dailyLog.getEmotion() != null && !dailyLog.getEmotion().isEmpty()) {
            data.put("emotion", dailyLog.getEmotion());
        }
        if (dailyLog.getSleepMinutes() > 0) {
            data.put("sleepMinutes", dailyLog.getSleepMinutes());
        }
        if (dailyLog.getWaterIntakeCup() > 0) {
            data.put("waterIntakeCup", dailyLog.getWaterIntakeCup());
        }
        if (dailyLog.getTotalWalkMinutes() > 0) {
            data.put("totalWalkMinutes", dailyLog.getTotalWalkMinutes());
        }
        if (dailyLog.getComment() != null && !dailyLog.getComment().isEmpty()) {
            data.put("comment", dailyLog.getComment());
        }
        if (dailyLog.getWeatherMain() != null && !dailyLog.getWeatherMain().isEmpty()) {
            data.put("weatherMain", dailyLog.getWeatherMain());
        }
        if (dailyLog.getWeatherTemp() != null) {
            data.put("weatherTemp", dailyLog.getWeatherTemp());
        }

        data.put("characterType", characterType.toUpperCase());

        return data.toString();
    }

    /**
     * JSON 응답에서 commentShort 추출
     */
    private String extractCommentShort(String jsonResponse) {
        try {
            JSONObject json = new JSONObject(jsonResponse);
            return json.optString("commentShort", getDefaultCommentShort());
        } catch (JSONException e) {
            logger.warn("Failed to parse JSON response for commentShort: {}", jsonResponse, e);
            return getDefaultCommentShort();
        }
    }

    /**
     * JSON 응답에서 dailySummary 추출
     */
    private String extractDailySummary(String jsonResponse) {
        try {
            JSONObject json = new JSONObject(jsonResponse);
            return json.optString("dailySummary", getDefaultDailySummary());
        } catch (JSONException e) {
            logger.warn("Failed to parse JSON response for dailySummary: {}", jsonResponse, e);
            return getDefaultDailySummary();
        }
    }

    /**
     * API 호출 실패 시 사용할 기본 JSON 응답
     */
    private String getDefaultJsonResponse() {
        JSONObject defaultResponse = new JSONObject();
        defaultResponse.put("commentShort", getDefaultCommentShort());
        defaultResponse.put("dailySummary", getDefaultDailySummary());
        return defaultResponse.toString();
    }

    /**
     * API 호출 실패 시 사용할 기본 commentShort (한줄 요약)
     */
    private String getDefaultCommentShort() {
        return "오늘 하루도 건강하게 보낸 날";
    }

    /**
     * API 호출 실패 시 사용할 기본 dailySummary (캐릭터 코멘트)
     */
    private String getDefaultDailySummary() {
        return "오늘도 건강 관리 수고했어! 내일도 함께 힘내보자~";
    }

    @Override
    public String generateTrailHighlight(String trailName, String region, String characterType,
            String dailyLogSummary) {
        try {
            CharacterToneType toneType = CharacterToneType.fromString(characterType);

            // 시스템 프롬프트: 산책로 하이라이트 생성에 특화
            String systemPrompt = "당신은 산책로 추천에 특화된 전문가입니다.\n"
                    + "사용자에게 특정 산책로가 왜 지금 상황에 잘 맞는지, 납득 가능한 이유를 중심으로 설명을 생성해야 합니다.\n\n"
                    + "제공되는 [사용자 오늘 일지]는 사용자의 하루 상태, 기분, 컨디션을 파악하기 위한 참고 자료입니다.\n"
                    + "산책로의 특징을 단순 나열하지 말고, 사용자의 현재 상태와 자연스럽게 연결해 추천 이유를 구성하세요.\n\n"

                    + "다음 규칙을 반드시 따르세요.\n\n"

                    + "[출력 형식 규칙]\n"
                    + "1. 출력은 반드시 JSON 형식이어야 합니다.\n"
                    + "2. JSON에는 아래 두 개의 필드만 포함하세요.\n"
                    + "   - \"intro\"\n"
                    + "   - \"comment\"\n\n"

                    + "[intro 작성 기준]\n"
                    + "- 캐릭터 말투를 사용하지 않습니다.\n"
                    + "- 존댓말을 사용합니다.\n"
                    + "- 산책로 자체의 특징을 객관적으로 전달하는 문장으로 1~2문장 작성합니다.\n"
                    + "- 지역명, 자연환경(강, 숲, 바다, 공원, 데크길 등), 걷기 난이도, 분위기(조용함/개방감/정돈됨 등)를 중심으로 설명합니다.\n"
                    + "- 과장된 감성 표현은 피하고, 실제로 그려지는 장면 위주로 서술합니다.\n\n"

                    + "[comment 작성 기준]\n"
                    + "- 반드시 캐릭터 말투를 사용합니다. (아래에 주어지는 캐릭터 시스템 프롬프트를 따를 것)\n"
                    + "- 사용자에게 직접 말을 건네는 형태로 1~2문장 작성합니다.\n"
                    + "- [사용자 오늘 일지]의 내용 중 감정, 피로, 일상의 흐름을 하나 이상 언급합니다.\n"
                    + "- 위로, 공감, 격려 중 하나 이상의 요소를 포함하되 과도한 감정 과장은 피합니다.\n"
                    + "- 이 산책로가 사용자의 오늘 컨디션에 왜 어울리는지 한 문장 안에 자연스럽게 연결하세요.\n\n"

                    + "[산책로 추천 관점]\n"
                    + "- 공부, 운동 성과, 기록 중심의 설명은 사용하지 않습니다.\n"
                    + "- ‘속도를 내야 하는 곳’, ‘힘든 코스’처럼 부담을 주는 표현은 피합니다.\n"
                    + "- 쉬어 가는 느낌, 생각을 정리할 수 있는 환경, 자연스럽게 걷기 좋은 흐름을 강조하세요.\n"
                    + "- 혼자 걸어도 어색하지 않은 분위기, 잠시 머물 수 있는 공간이 떠오르면 긍정적으로 반영합니다.\n\n"

                    + "[금지 사항]\n"
                    + "- 명령형 문장 사용 금지\n"
                    + "- 과도한 감성 문구 또는 시적 표현 남용 금지\n"
                    + "- intro에 캐릭터 말투 사용 금지\n"
                    + "- JSON 외의 텍스트 출력 금지\n\n"

                    + toneType.getSystemPrompt();

            // 사용자 프롬프트: 산책로 정보 + 일지 정보
            String userPrompt = buildTrailUserPrompt(trailName, region, dailyLogSummary);

            logger.info("[산책로 하이라이트 생성 시작] trailName: {}, region: {}, characterType: {}",
                    trailName, region, characterType);

            // GPT API 호출
            ChatCompletionResponse response = gmsOpenAiClient.callWithMessages(
                    model, 300, 0.8, systemPrompt, userPrompt);

            String content = gmsOpenAiClient.extractContent(response);

            if (content != null && !content.isEmpty()) {
                logger.info("[산책로 하이라이트 생성 성공] content: {}", content);
                return extractJson(content);
            } else {
                logger.warn("[산책로 하이라이트 생성 실패] 응답 content가 비어있음. 기본값 반환");
                return getDefaultTrailHighlightJson(trailName);
            }
        } catch (Exception e) {
            logger.error("[산책로 하이라이트 생성 중 예외 발생] trailName: {}, 에러: {}",
                    trailName, e.getMessage(), e);
            return getDefaultTrailHighlightJson(trailName);
        }
    }

    /**
     * 산책로 하이라이트 생성용 시스템 프롬프트 (삭제됨 - generateTrailHighlight 내부로 통합)
     */
    // private String buildTrailSystemPrompt(CharacterToneType toneType) ...

    /**
     * 산책로 정보를 JSON 형식으로 구성
     */
    private String buildTrailUserPrompt(String trailName, String region, String dailyLogSummary) {
        JSONObject data = new JSONObject();
        data.put("trailName", trailName);
        data.put("region", region);
        data.put("dailyLog", dailyLogSummary);

        return "다음 산책로에 대한 추천 설명을 생성해주세요:\n" + data.toString();
    }

    /**
     * AI 호출 실패 시 기본 하이라이트 JSON
     */
    private String getDefaultTrailHighlightJson(String trailName) {
        JSONObject json = new JSONObject();
        json.put("intro", String.format("%s은(는) 산책하기 좋은 곳이에요. 가볍게 걸으며 힐링해보세요.", trailName));
        json.put("comment", "같이 걸으면서 이야기하면 정말 좋겠다! 🌿");
        return json.toString();
    }

    @Override
    public String recommendBestCafe(String cafesInfo, String dailyLogSummary) {
        try {
            CharacterToneType toneType = CharacterToneType.fromString("water");

            // 시스템 프롬프트: 카페 추천 전문가 (물 캐릭터)
            String systemPrompt = "당신은 감성적이되 판단 기준이 명확한 카페 큐레이터입니다.\n"
                    + "목표는 제공된 [카페 후보 리스트] 안에서, 사용자의 오늘 상태에 가장 잘 어울리는 카페 단 한 곳을 선택해 추천하는 것입니다.\n"
                    + "새로운 카페를 만들어내지 말고, 반드시 주어진 후보 중에서만 선택해야 합니다.\n\n"

                    + "제공되는 [사용자 오늘 일지]는 사용자의 감정, 컨디션, 하루 흐름을 파악하기 위한 참고 자료입니다.\n"
                    + "카페의 분위기와 사용자의 현재 상태를 자연스럽게 연결해 추천 이유를 구성하세요.\n\n"

                    + "[중요 원칙]\n"
                    + "1. 반드시 [카페 후보 리스트]에 등장하는 카페만 선택하세요.\n"
                    + "   - 새로운 카페 이름을 만들어내지 마세요.\n"
                    + "   - cafeName 값은 후보 리스트에 있는 카페명과 최대한 동일하게 사용하세요.\n"
                    + "2. 후보가 여러 개여도 최종 추천은 오직 한 곳만 허용됩니다.\n"
                    + "3. 출력은 반드시 JSON 한 개만 반환해야 하며, JSON 외의 문장은 절대 출력하지 마세요.\n\n"

                    + "[카페 후보 리스트 형식 안내]\n"
                    + "- 여러 개의 카페가 순서대로 나열됩니다.\n"
                    + "- 각 카페는 다음 정보를 포함할 수 있습니다.\n"
                    + "--------------------------------------------------\n"
                    + "카페명: {카페 이름}\n"
                    + "주소: {도로명주소 또는 지번주소}\n"
                    + "카카오맵 URL: {카카오맵 상세 페이지 URL}\n"
                    + "블로그 리뷰 요약:\n"
                    + "- {블로그 리뷰 텍스트 1}\n"
                    + "- {블로그 리뷰 텍스트 2}\n"
                    + "...\n"
                    + "--------------------------------------------------\n\n"

                    + "[카페 선택 기준 (우선순위)]\n"
                    + "1. 분위기와 감성\n"
                    + "- 블로그 리뷰에서 따뜻함, 차분함, 아늑함, 편안함, 힐링, 대화하기 좋음 등의 표현이 반복적으로 등장하는 곳을 우선 고려하세요.\n"
                    + "- 화려함이나 트렌디함보다, 머물기 편안한 분위기를 더 중요하게 평가하세요.\n\n"

                    + "2. 오래 머물며 쉬기 좋은 환경\n"
                    + "- 카페명에 스터디카페라는 단어가 포함되어 있으면 해당 후보는 제외하세요.\n"
                    + "- '오래 있어도 눈치 안 보인다', '시간 가는 줄 모르고 있었다'와 같은 표현은 강한 긍정 신호로 간주하세요.\n\n"

                    + "3. 메뉴의 매력도\n"
                    + "- 시그니처 메뉴, 디저트, 특별한 음료 등 구체적인 메뉴 언급이 있는 곳을 긍정적으로 평가하세요.\n"
                    + "- 단순히 '무난하다'는 평가보다, 경험이 떠오르는 메뉴 설명을 더 높게 봅니다.\n\n"

                    + "4. 부정 리뷰 필터링\n"
                    + "- '시끄럽다', '불친절하다', '실망했다', '별로였다'와 같은 표현이 반복되면 해당 후보는 우선순위를 낮추세요.\n"
                    + "- 특히 소음, 응대, 분위기 관련 부정 의견은 민감하게 반영하세요.\n\n"

                    + "5. 후보가 비슷할 경우의 선택 기준\n"
                    + "- 리뷰에서 감정이나 상황 묘사가 더 풍부한 곳을 선택하세요.\n"
                    + "- 실제로 그 공간에 앉아 있는 장면이 자연스럽게 그려지는 카페를 우선합니다.\n\n"

                    + "6. 사용자 오늘 상태 반영\n"
                    + "- [사용자 오늘 일지]에 나타난 감정, 날씨, 컨디션에 어울리는 분위기의 카페를 선택하세요.\n"
                    + "- 지친 날에는 조용하고 안정적인 공간, 기분이 괜찮은 날에는 부드럽게 활기가 느껴지는 공간이 어울립니다.\n\n"

                    + "[출력 형식]\n"
                    + "아래 필드를 포함한 하나의 JSON 객체만 출력하세요.\n"
                    + "key 이름은 그대로 사용하고, 모든 값은 문자열(String)로 작성합니다.\n\n"

                    + "{\n"
                    + "  \"cafeName\": \"카페 이름\",\n"
                    + "  \"signatureMenu\": \"대표 메뉴 또는 분위기와 잘 어울리는 메뉴\",\n"
                    + "  \"intro\": \"카페를 객관적으로 소개하는 2줄 내외의 설명 (존댓말, 캐릭터 말투 금지)\",\n"
                    + "  \"comment\": \"물(Water) 캐릭터의 말투로 작성한 추천 멘트. 사용자 오늘 일지와 연결해 공감하거나 위로하는 내용 포함\"\n"
                    + "}\n\n"

                    + "[필드별 세부 규칙]\n"
                    + "1. cafeName\n"
                    + "- 반드시 후보 리스트에 등장한 카페명 중 하나여야 합니다.\n\n"

                    + "2. signatureMenu\n"
                    + "- 리뷰에 자주 등장하는 메뉴가 있으면 해당 메뉴를 사용하세요.\n"
                    + "- 없다면, 카페 분위기에 어울리는 메뉴를 하나만 자연스럽게 선택하세요.\n\n"

                    + "3. intro\n"
                    + "- 정보 전달 위주로 작성합니다.\n"
                    + "- 카페의 분위기, 공간 특징을 존댓말 서술형으로 2줄 내외로 설명하세요.\n\n"

                    + "4. comment\n"
                    + "- 2~3문장으로 작성합니다.\n"
                    + "- 물(Water) 캐릭터처럼 부드럽고 차분한 말투를 사용하세요.\n"
                    + "- 카페에 머무는 느낌과 사용자 오늘 상태를 자연스럽게 연결해 공감하세요.\n\n"

                    + "[형식 관련 주의사항]\n"
                    + "- JSON 앞뒤에 어떤 문장도 추가하지 마세요.\n"
                    + "- 코드 블록 표시는 사용하지 마세요.\n"
                    + "- key는 반드시 cafeName, signatureMenu, intro, comment 4개만 사용하세요.\n\n"

                    + toneType.getSystemPrompt();

            // 사용자 프롬프트: 카페 후보 정보 + 일지 정보
            String userPrompt = "[카페 후보 리스트]\n" + cafesInfo + "\n\n"
                    + "[사용자 오늘 일지]\n" + dailyLogSummary;

            logger.info("[카페 추천 생성 시작] 후보 정보 길이: {}", cafesInfo.length());

            // GPT API 호출
            ChatCompletionResponse response = gmsOpenAiClient.callWithMessages(
                    model, 500, 0.7, systemPrompt, userPrompt);

            String content = gmsOpenAiClient.extractContent(response);

            if (content != null && !content.isEmpty()) {
                logger.info("[카페 추천 생성 성공] content: {}", content);
                return extractJson(content);
            } else {
                logger.warn("[카페 추천 생성 실패] 응답 content가 비어있음.");
                return null;
            }
        } catch (Exception e) {
            logger.error("[카페 추천 생성 중 예외 발생] 에러: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     *
     * @param monthlyType   monthly결과에 의한 감정 타입 (NO_DATA, INSUFFICIENT_DATA, STRONG,
     *                      POINT)
     * @param characterType 캐릭터 말투 타입 (wind, water, grass, earth)
     * @return JSON 형식의 분석 결과
     */
    @Override
    public String generateMonthlySummary(String monthlyType, String characterType) {
        try {
            String jsonResponse = generateMonthlyAnalysis(monthlyType, characterType);
            return extractMonthlySummary(jsonResponse);

        } catch (Exception e) {
            logger.error("Failed to generate monthly summary for monthlyType: {}, characterType: {}",
                    monthlyType, characterType, e);
            return getDefaultMonthlySummary();
        }
    }

    private String generateMonthlyAnalysis(String monthlyType, String characterType) {
        try {
            String templateJson = AiTemplateLoader.loadMonthlyTemplateJson();

            String systemPrompt = MonthlyAiPromptTemplate.buildSystemPrompt(
                    CharacterToneType.fromString(characterType));

            String userPrompt = String.format("""
                    {
                      "monthlyType": "%s",
                      "characterType": "%s",
                      "templateSentences": %s
                    }
                    """, monthlyType, characterType, templateJson);

            logger.info("[월간 요약 생성 시작] monthlyType: {}, characterType: {}",
                    monthlyType, characterType);

            ChatCompletionResponse response = gmsOpenAiClient.callWithMessages(
                    model, maxTokens, temperature, systemPrompt, userPrompt);

            String content = gmsOpenAiClient.extractContent(response);
            if (content != null && !content.isEmpty()) {
                logger.info("[월간 요약 생성 성공] content: {}", content);
                return content;
            } else {
                logger.warn("[월간 요약 생성 실패] 응답 content가 비어있음");
                return getDefaultMonthlySummaryJson();
            }

        } catch (Exception e) {
            logger.error("AI monthly summary generation failed: {}", e.getMessage(), e);
            return getDefaultMonthlySummaryJson();
        }
    }

    /**
     * 응답 텍스트에서 JSON 블록만 추출
     */
    private String extractJson(String content) {
        content = content.trim();
        if (content.startsWith("```json")) {
            content = content.substring(7);
        } else if (content.startsWith("```")) {
            content = content.substring(3);
        }
        if (content.endsWith("```")) {
            content = content.substring(0, content.length() - 3);
        }
        return content.trim();
    }

    @Override
    public String getRecipeKeyword(String dailyLogSummary, java.util.List<String> mealDetails) {
        try {
            CharacterToneType toneType = CharacterToneType.fromString("earth");

            String systemPrompt = "당신은 집밥 레시피를 추천하는 영양사입니다.\n"
                    + "입력으로 [사용자 오늘 일지 요약]과 [최근 식단 상세 목록]이 제공됩니다.\n"
                    + "목표는 사용자의 오늘 상태와 최근 식단 흐름을 고려해, 집에서 30분 내외로 만들 수 있는 레시피 1개를 추천하는 것입니다.\n\n"

                    + "다음 규칙을 반드시 따르세요.\n\n"

                    + "[추천 기준]\n"
                    + "1) 조리 난이도/시간\n"
                    + "- 30분 내외(최대 35분)로 가능한 간단한 요리를 추천하세요.\n"
                    + "- 오븐, 튀김처럼 장비/과정이 복잡한 요리는 피하세요.\n\n"
                    + "2) 최근 식단과의 균형\n"
                    + "- mealDetails에 '기름짐/튀김/고기 위주'가 많으면: 채소, 단백질 중심의 담백한 요리를 우선하세요.\n"
                    + "- mealDetails에 '샐러드/가벼움/탄수 위주'가 많으면: 포만감 있는 단백질/따뜻한 국물/한 그릇 요리를 우선하세요.\n"
                    + "- 특정 재료가 반복되면(예: 닭가슴살만 반복): 다른 단백질(두부/계란/생선/콩류 등)로 변주를 주세요.\n\n"
                    + "3) 사용자 오늘 컨디션 반영\n"
                    + "- 피곤/스트레스/기운 없음: 씹기 편하고 부담 적은 따뜻한 요리(국/덮밥/계란/두부 등)를 우선하세요.\n"
                    + "- 기분 좋음/활동 많음: 상큼한 요소(레몬/토마토/허브) 또는 다양한 식감이 있는 요리를 고려하세요.\n"
                    + "- 물 섭취/수면이 부족한 뉘앙스가 있으면: 지나치게 자극적인 메뉴(매운/짠)를 피하세요.\n\n"
                    + "4) 실현 가능성\n"
                    + "- 한국 가정에서 구하기 쉬운 재료를 기준으로 하세요.\n"
                    + "- 특정 브랜드/식당/배달 메뉴 추천은 금지입니다. 반드시 '레시피'로 추천하세요.\n\n"

                    + "[출력 형식 규칙]\n"
                    + "1. 결과는 오직 JSON 형식으로만 출력하세요. JSON 외 텍스트는 금지입니다.\n"
                    + "2. JSON 필드는 아래 3개만 포함하세요.\n"
                    + "   - \"dishName\": 추천 요리 이름(한국어, 너무 길지 않게)\n"
                    + "   - \"searchQuery\": 유튜브 검색용 쿼리(한국어). 반드시 \"레시피\" 또는 \"만드는 법\"을 포함하세요.\n"
                    + "   - \"cookTimeMin\": 예상 조리 시간(정수, 분 단위)\n"
                    + "3. dishName과 searchQuery는 서로 일치해야 합니다.\n"
                    + "4. cookTimeMin은 10~35 범위의 정수로만 출력하세요.\n\n"

                    + "[흙(Earth) 캐릭터 관점]\n"
                    + "- 선택 기준은 '편안함, 안정감, 부담 없음, 기본에 충실함'입니다.\n"
                    + "- 자극적/극단적(초저탄/초고단 등) 표현은 피하고, 무난하고 균형 잡힌 방향으로 추천하세요.\n"
                    + toneType.getSystemPrompt();

            JSONObject userData = new JSONObject();
            userData.put("recentMeals", mealDetails);
            userData.put("todayLog", dailyLogSummary);

            String userPrompt = "다음 사용자를 위한 레시피를 추천해주세요:\n" + userData.toString();

            logger.info("[레시피 키워드 추출 시작]");

            ChatCompletionResponse response = gmsOpenAiClient.callWithMessages(
                    model, 300, 0.5, systemPrompt, userPrompt);

            String content = gmsOpenAiClient.extractContent(response);

            if (content != null && !content.isEmpty()) {
                logger.info("[레시피 키워드 추출 성공] content: {}", content);
                return extractJson(content);
            } else {
                return null;
            }
        } catch (Exception e) {
            logger.error("[레시피 키워드 추출 실패]", e);
            return null;
        }
    }

    @Override
    public String pickBestRecipeVideo(java.util.List<com.sunlightnote.external.youtube.YoutubeVideoDto> videos,
            String characterType) {
        try {
            CharacterToneType toneType = CharacterToneType.fromString(characterType);

            // 영상 목록을 간단한 텍스트로 변환
            StringBuilder videoListStr = new StringBuilder();
            for (int i = 0; i < videos.size(); i++) {
                com.sunlightnote.external.youtube.YoutubeVideoDto v = videos.get(i);
                videoListStr.append(String.format("[%d] ID: %s, 제목: %s, 채널: %s, 길이: %s\n", i, v.getVideoId(),
                        v.getTitle(), v.getChannelTitle(),
                        v.getDuration()));
            }

            String systemPrompt = "당신은 사용자에게 적합한 레시피 영상을 추천하는 큐레이터입니다.\n"
                    + "검색된 유튜브 레시피 영상들 중에서 사용자가 선호할만한 영상 하나를 골라주세요.\n\n"

                    + "[출력 형식 규칙]\n"
                    + "1. 결과는 오직 JSON 형식으로만 출력하세요.\n"
                    + "2. JSON에는 아래 세 개의 필드만 포함하세요.\n"
                    + "   - \"videoId\": 선택한 영상의 ID\n"
                    + "   - \"intro\": 영상에 대한 객관적 설명 (캐릭터 말투 제외, 존댓말)\n"
                    + "   - \"comment\": 흙(Earth) 캐릭터 말투로 작성된 추천 멘트\n\n"

                    + "[영상 선택 기준]\n"
                    + "1. 영상 길이가 너무 길지 않은 것을 우선하세요.\n"
                    + "2. 제목이 레시피와 명확히 관련된 것을 선택하세요.\n"
                    + "3. 채널 신뢰도를 고려하세요 (유명 채널, 조회수 등).\n"
                    + "4. 요리 레시피 영상만을 추천하세요.\n\n"

                    + "[intro 작성 기준]\n"
                    + "- 캐릭터 말투를 사용하지 않습니다.\n"
                    + "- 존댓말을 사용합니다.\n"
                    + "- 영상의 특징을 객관적으로 전달하는 1~2문장으로 작성합니다.\n"
                    + "- 영상 제목, 채널명, 영상 길이, 조리 난이도 등을 중심으로 설명합니다.\n\n"

                    + "[comment 작성 기준]\n"
                    + "- 반드시 흙(Earth) 캐릭터 말투를 사용합니다.\n"
                    + "- 사용자에게 직접 말을 건네는 형태로 1~2문장 작성합니다.\n"
                    + "- 영상의 장점과 추천 이유를 진중하고 따뜻하게 작성하세요.\n"
                    + "- 과도한 감정 과장은 피합니다.\n\n"

                    + toneType.getSystemPrompt();

            String userPrompt = "[영상 후보 목록]\n" + videoListStr.toString();
            System.out.println("[영상 후보 목록]\n" + userPrompt);

            logger.info("[최적 레시피 영상 선택 시작]");

            ChatCompletionResponse response = gmsOpenAiClient.callWithMessages(
                    model, 500, 0.7, systemPrompt, userPrompt);

            String content = gmsOpenAiClient.extractContent(response);

            if (content != null && !content.isEmpty()) {
                logger.info("[최적 레시피 영상 선택 성공] content: {}", content);
                String jsonStr = extractJson(content);

                return jsonStr;
            } else {
                return null;
            }
        } catch (Exception e) {
            logger.error("[최적 레시피 영상 선택 실패]", e);
            return null;
        }
    }

    /*
     * JSON 응답에서 monthlySummary 추출
     */

    private String extractMonthlySummary(String jsonResponse) {
        try {
            logger.info("AI 응답 JSON: {}", jsonResponse);

            JSONObject json = new JSONObject(jsonResponse);

            // JSON 키 확인용 로그
            logger.info("JSON 키 목록: {}", json.keys());

            String monthlySummary = json.optString("monthlySummary");

            if (monthlySummary.isEmpty()) {
                logger.warn("monthlySummary 키가 비어있거나 없음. 기본값 사용");
                return getDefaultMonthlySummary();
            }

            logger.info("추출된 monthlySummary: {}", monthlySummary);
            return monthlySummary;

        } catch (JSONException e) {
            logger.warn("Failed to parse JSON response for monthlySummary: {}", jsonResponse, e);
            return getDefaultMonthlySummary();
        }
    }

    /**
     * API 호출 실패 시 사용할 기본 월간 요약
     */
    private String getDefaultMonthlySummary() {
        return "이번 달도 나름대로의 의미가 있었던 것 같아. 다음 달도 함께 해보자!";
    }

    /**
     * API 호출 실패 시 기본 JSON 응답
     */
    private String getDefaultMonthlySummaryJson() {
        return String.format("{ \"monthlySummary\": \"%s\" }", getDefaultMonthlySummary());
    }
}
