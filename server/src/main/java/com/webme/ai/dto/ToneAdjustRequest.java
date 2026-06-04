package com.webme.ai.dto;

import jakarta.validation.constraints.NotBlank;

public class ToneAdjustRequest {
    @NotBlank(message = "Content is required")
    private String content;

    @NotBlank(message = "Tone is required")
    private String tone;

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getTone() { return tone; }
    public void setTone(String tone) { this.tone = tone; }
}
