package com.sergiofeitosa.mentor_ia.ai;

public record ChatMessage(Role role, String content) {

    public enum Role {
        SYSTEM, USER, ASSISTANT
    }
}
