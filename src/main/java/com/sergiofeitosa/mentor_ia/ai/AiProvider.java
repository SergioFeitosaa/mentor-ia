package com.sergiofeitosa.mentor_ia.ai;

import java.util.List;

public interface AiProvider {

    ChatResponse chat(List<ChatMessage> messages);
}
