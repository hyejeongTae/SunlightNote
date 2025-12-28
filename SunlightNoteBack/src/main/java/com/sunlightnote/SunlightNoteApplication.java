package com.sunlightnote;

import com.sunlightnote.global.oauth.KakaoOAuthProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(KakaoOAuthProperties.class)
public class SunlightNoteApplication {

    public static void main(String[] args) {
        SpringApplication.run(SunlightNoteApplication.class, args);
    }

}
