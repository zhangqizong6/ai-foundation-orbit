package com.foundation.ai.llm.chat;

import com.foundation.ai.core.context.Context;
import com.foundation.ai.core.message.Message;
import com.foundation.ai.core.message.MessageRole;
import com.foundation.ai.core.message.TextContent;
import com.foundation.ai.core.metadata.Metadata;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ChatRequestSnapshotTest {

    @Test
    void requestsCaptureDifferentTurnsOfTheSameSession() {
        Context session = new Context();
        session.addMessage(new Message(MessageRole.USER, new TextContent("question")));
        ChatRequest first = new ChatRequest("model", session);

        session.addMessage(new Message(MessageRole.ASSISTANT, new TextContent("answer")));
        session.addMessage(new Message(MessageRole.USER, new TextContent("follow-up")));
        ChatRequest second = new ChatRequest("model", session);
        session.clearMessages();

        assertThat(first.getContext().getMessages()).extracting(Message::getRole)
                .containsExactly(MessageRole.USER);
        assertThat(second.getContext().getMessages()).extracting(Message::getRole)
                .containsExactly(MessageRole.USER, MessageRole.ASSISTANT, MessageRole.USER);
        assertThat(session.messageCount()).isZero();
    }

    @Test
    void isolatesAllThreeMetadataMapsFromTheirOriginalOwners() {
        Context session = new Context();
        session.getMetadata().put("id", "session");
        Message message = new Message(MessageRole.USER, new TextContent("hello"));
        message.getMetadata().put("id", "message");
        session.addMessage(message);
        Metadata metadata = new Metadata();
        metadata.put("id", "request");
        ChatRequest request = new ChatRequest("model", session, new ChatOptions(), metadata);

        metadata.remove("id");
        session.getMetadata().put("id", "changed");
        message.getMetadata().remove("id");

        Context snapshot = request.getContext();
        assertThat(request.getMetadata().get("id")).isEqualTo("request");
        assertThat(snapshot.getMetadata().get("id")).isEqualTo("session");
        assertThat(snapshot.getMessages().get(0).getMetadata().get("id")).isEqualTo("message");
    }

    @Test
    void changingReturnedCopiesDoesNotAffectLaterReads() {
        Context session = new Context();
        session.addMessage(new Message(MessageRole.USER, new TextContent("hello")));
        ChatRequest request = new ChatRequest("model", session);

        Context copy = request.getContext();
        copy.getMessages().get(0).getMetadata().put("key", "changed");
        copy.getMetadata().put("key", "changed");
        copy.clearMessages();
        request.getMetadata().put("key", "changed");

        Context fresh = request.getContext();
        assertThat(fresh.messageCount()).isOne();
        assertThat(fresh.getMessages().get(0).getMetadata().isEmpty()).isTrue();
        assertThat(fresh.getMetadata().isEmpty()).isTrue();
        assertThat(request.getMetadata().isEmpty()).isTrue();
        assertThat(session.messageCount()).isOne();
    }
}
