package com.harsh.chatappwithwebsocket.services;

import com.harsh.chatappwithwebsocket.entities.AppUser;
import com.harsh.chatappwithwebsocket.entities.ChatGroup;
import com.harsh.chatappwithwebsocket.entities.ChatType;
import com.harsh.chatappwithwebsocket.entities.Message;
import com.harsh.chatappwithwebsocket.repositories.AppUserRepository;
import com.harsh.chatappwithwebsocket.repositories.ChatGroupRepository;
import com.harsh.chatappwithwebsocket.repositories.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final AppUserRepository userRepo;
    private final ChatGroupRepository groupRepo;
    private final MessageRepository messageRepo;

    public AppUser registerOrLogin(String phoneNumber, String name) {
        return userRepo.findByPhoneNumber(phoneNumber)
                .orElseGet(() -> {
                    AppUser newUser = new AppUser();
                    newUser.setPhoneNumber(phoneNumber);
                    newUser.setName(name);
                    return userRepo.save(newUser);
                });
    }

    @Transactional
    public ChatGroup createGroup(String groupName, String creatorPhone, List<String> memberPhones) {
        ChatGroup group = new ChatGroup();
        group.setGroupName(groupName);
        group.setType(ChatType.GROUP);

        memberPhones.add(creatorPhone);

        for (String phone : memberPhones) {
            userRepo.findByPhoneNumber(phone).ifPresent(user -> {
                group.getMembers().add(user);
            });
        }

        return groupRepo.save(group);
    }

    @Transactional
    public ChatGroup createOrGetIndividualChat(String senderPhone, String receiverPhone) {
        // 1. Check if chat already exists
        AppUser sender = userRepo.findByPhoneNumber(senderPhone)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        AppUser receiver = userRepo.findByPhoneNumber(receiverPhone)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        // Naive approach: Retrieve all groups for sender, check if any contains
        // receiver and is INDIVIDUAL
        // In Prod: Use a custom JPQL query
        List<ChatGroup> senderGroups = groupRepo.findByMembersContaining(sender);

        for (ChatGroup g : senderGroups) {
            if (g.getType() == ChatType.INDIVIDUAL && g.getMembers().contains(receiver)) {
                return g;
            }
        }

        // 2. Create new
        ChatGroup newChat = new ChatGroup();
        newChat.setType(ChatType.INDIVIDUAL);
        newChat.setGroupName(null); // No name for 1-to-1
        newChat.getMembers().add(sender);
        newChat.getMembers().add(receiver);
        return groupRepo.save(newChat);
    }

    public List<ChatGroup> getGroupsForUser(String phoneNumber) {
        AppUser user = userRepo.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return groupRepo.findByMembersContaining(user);
    }

    @Transactional
    public Message saveMessage(Long groupId, Message message) {
        ChatGroup group = groupRepo.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        message.setGroup(group);
        message.setTimestamp(new Date());

        return messageRepo.save(message);
    }

    public List<Message> getGroupHistory(Long groupId) {
        return messageRepo.findByGroupIdOrderByTimestampAsc(groupId);
    }
}