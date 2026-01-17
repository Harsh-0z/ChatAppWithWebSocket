package com.harsh.chatappwithwebsocket.controller;


import com.harsh.chatappwithwebsocket.entities.Message;
import com.harsh.chatappwithwebsocket.services.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class WebSocketChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;

    // Client sends to: /app/chat/{groupId}
    @MessageMapping("/chat/{groupId}")
    public void sendMessage(@DestinationVariable Long groupId, @Payload Message message) {

        // 1. Save to Database
        // (ChatService handles setting the Timestamp and linking the Group entity)
        Message savedMsg = chatService.saveMessage(groupId, message);

        // 2. Dynamic Broadcast
        // We send the message ONLY to people subscribed to "/topic/group/{groupId}"
        messagingTemplate.convertAndSend("/topic/group/" + groupId, savedMsg);
    }
}