package com.example.wechat.controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.example.wechat.dto.MessageDto;
import com.example.wechat.model.Group;
import com.example.wechat.model.Message;
import com.example.wechat.model.User;
import com.example.wechat.repository.GroupRepository;
import com.example.wechat.repository.MessageRepository;
import com.example.wechat.repository.UserRepository;

@Controller
public class WebSocketController {

    @Autowired private SimpMessagingTemplate messagingTemplate;
    @Autowired private UserRepository userRepository;
    @Autowired private MessageRepository messageRepository;
    @Autowired private GroupRepository groupRepository;

    @MessageMapping("/chat")
    public void handleChatMessage(MessageDto messageDto) {
        Message message = new Message();
        message.setContent(messageDto.getContent());
        message.setTimestamp(LocalDateTime.now());

        User sender = userRepository.findById(messageDto.getSenderId()).orElseThrow();
        message.setSender(sender);

        if (messageDto.getGroupId() != null) {
            // Group message
            Group group = groupRepository.findById(messageDto.getGroupId()).orElseThrow();
            message.setGroup(group);
            messageRepository.save(message);
            messagingTemplate.convertAndSend("/topic/group/" + group.getId(), messageDto);
        } else if (messageDto.getReceiverId() != null) {
            // Private message
            User receiver = userRepository.findById(messageDto.getReceiverId()).orElseThrow();
            message.setReceiver(receiver);
            messageRepository.save(message);
            messagingTemplate.convertAndSendToUser(receiver.getUsername(), "/queue/messages", messageDto);
        }
    }
}
