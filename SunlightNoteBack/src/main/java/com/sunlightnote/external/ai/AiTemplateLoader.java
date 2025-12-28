package com.sunlightnote.external.ai;

import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class AiTemplateLoader {
    public static String loadMonthlyTemplateJson() {
        try {
            ClassPathResource resource = new ClassPathResource("ai/monthly_summary_templates.json");
            return Files.readString(resource.getFile().toPath(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load monthly summary JSON template", e);
        }
    }
}
