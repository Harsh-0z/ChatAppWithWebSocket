package com.harsh.chatappwithwebsocket.entities;


import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Entity
@Data
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String senderName;
    private String content;
    private Date timestamp;

    // Link message to a specific group
    @ManyToOne
    @JoinColumn(name = "group_id")
    private ChatGroup group;
}