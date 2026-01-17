package com.harsh.chatappwithwebsocket.repositories;

import com.harsh.chatappwithwebsocket.entities.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByGroupIdOrderByTimestampAsc(Long groupId);
}
