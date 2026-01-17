package com.harsh.chatappwithwebsocket.repositories;



import com.harsh.chatappwithwebsocket.entities.AppUser;
import com.harsh.chatappwithwebsocket.entities.ChatGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatGroupRepository extends JpaRepository<ChatGroup, Long> {
    List<ChatGroup> findByMembersContaining(AppUser user);
}
