package com.harsh.chatappwithwebsocket.controller;

import com.harsh.chatappwithwebsocket.entities.AppUser;
import com.harsh.chatappwithwebsocket.entities.ChatGroup;
import com.harsh.chatappwithwebsocket.entities.Message;
import com.harsh.chatappwithwebsocket.services.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allow frontend to call this
public class UserGroupRestController {

    private final ChatService chatService;

    @PostMapping("/user/login")
    public ResponseEntity<AppUser> loginOrRegister(
            @RequestBody com.harsh.chatappwithwebsocket.dto.LoginRequest request) {
        AppUser user = chatService.registerOrLogin(request.getPhone(), request.getName());
        return ResponseEntity.ok(user);
    }

    @PostMapping("/groups/create")
    public ResponseEntity<ChatGroup> createGroup(@RequestParam String name,
            @RequestParam String myPhone,
            @RequestBody List<String> memberPhones) {
        ChatGroup group = chatService.createGroup(name, myPhone, memberPhones);
        return ResponseEntity.ok(group);
    }

    @PostMapping("/chat/individual")
    public ResponseEntity<ChatGroup> createIndividualChat(
            @RequestBody com.harsh.chatappwithwebsocket.dto.IndividualChatRequest request) {
        ChatGroup chat = chatService.createOrGetIndividualChat(request.getSenderPhone(), request.getReceiverPhone());
        return ResponseEntity.ok(chat);
    }

    @GetMapping("/groups/user/{phoneNumber}")
    public ResponseEntity<List<ChatGroup>> getMyGroups(@PathVariable String phoneNumber) {
        List<ChatGroup> groups = chatService.getGroupsForUser(phoneNumber);
        return ResponseEntity.ok(groups);
    }

    @GetMapping("/groups/{groupId}/messages")
    public ResponseEntity<List<Message>> getGroupHistory(@PathVariable Long groupId) {
        List<Message> history = chatService.getGroupHistory(groupId);
        return ResponseEntity.ok(history);
    }
}