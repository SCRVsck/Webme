package com.webme.ai.dto;

import jakarta.validation.constraints.NotBlank;

public class TranslateRequest {
    @NotBlank(message = "Content is required")
    private String content;

    @NotBlank(message = "Target language is required")
    private String lang;

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
}
