package com.webme.ai.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class SummarizeRequest {
    @NotEmpty(message = "Messages list must not be empty")
    private List<String> messages;

    public List<String> getMessages() { return messages; }
    public void setMessages(List<String> messages) { this.messages = messages; }
}
