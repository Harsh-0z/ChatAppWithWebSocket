package com.harsh.chatappwithwebsocket.dto;

import lombok.Data;

@Data
public class IndividualChatRequest {
    private String senderPhone;
    private String receiverPhone;
}
