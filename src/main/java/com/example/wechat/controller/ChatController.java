package com.example.wechat.controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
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
public class ChatController {

    @Autowired private SimpMessagingTemplate messagingTemplate;
    @Autowired private UserRepository userRepository;
    @Autowired private GroupRepository groupRepository;
    @Autowired private MessageRepository messageRepository;

    @MessageMapping("/chat/private")
    public void sendPrivate(@Payload MessageDto messageDto) {
        User sender = userRepository.findById(messageDto.getSenderId()).orElseThrow();
        User receiver = userRepository.findById(messageDto.getReceiverId()).orElseThrow();

        Message msg = new Message();
        msg.setSender(sender);
        msg.setReceiver(receiver);
        msg.setContent(messageDto.getContent());
        msg.setTimestamp(LocalDateTime.now());

        messageRepository.save(msg);

        messagingTemplate.convertAndSendToUser(
                receiver.getUsername(), "/queue/messages", messageDto
        );
    }

    @MessageMapping("/chat/group/{groupId}")
    public void sendGroup(@DestinationVariable Long groupId, @Payload MessageDto messageDto) {
        User sender = userRepository.findById(messageDto.getSenderId()).orElseThrow();
        Group group = groupRepository.findById(groupId).orElseThrow();

        Message msg = new Message();
        msg.setSender(sender);
        msg.setGroup(group);
        msg.setContent(messageDto.getContent());
        msg.setTimestamp(LocalDateTime.now());

        messageRepository.save(msg);

        // Send to all group members
        for (User member : group.getMembers()) {
            if (!member.getId().equals(sender.getId())) {
                messagingTemplate.convertAndSendToUser(
                        member.getUsername(), "/queue/messages", messageDto
                );
            }
        }
    }
}
