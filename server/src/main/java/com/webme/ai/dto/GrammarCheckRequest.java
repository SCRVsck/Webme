package com.webme.ai.dto;

import jakarta.validation.constraints.NotBlank;

public class GrammarCheckRequest {
    @NotBlank(message = "Content is required")
    private String content;

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
