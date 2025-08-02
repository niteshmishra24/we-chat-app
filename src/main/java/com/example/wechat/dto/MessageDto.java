package com.example.wechat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {
    private String content;
    private Long senderId;
    private Long receiverId; // Optional: for private message
    private Long groupId;    // Optional: for group message
}
