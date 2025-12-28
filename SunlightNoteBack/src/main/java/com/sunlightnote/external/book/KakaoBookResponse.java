package com.sunlightnote.external.book;

import java.util.List;

public class KakaoBookResponse {

    private List<KakaoBookDocument> documents;

    public List<KakaoBookDocument> getDocuments() {
        return documents;
    }

    public void setDocuments(List<KakaoBookDocument> documents) {
        this.documents = documents;
    }
}
