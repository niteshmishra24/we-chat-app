package com.example.wechat.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.wechat.dto.MessageDto;
import com.example.wechat.model.Group;
import com.example.wechat.model.Message;
import com.example.wechat.model.User;
import com.example.wechat.repository.GroupRepository;
import com.example.wechat.repository.MessageRepository;
import com.example.wechat.repository.UserRepository;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired private MessageRepository messageRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private GroupRepository groupRepository;

    @PostMapping("/private")
    public ResponseEntity<?> sendPrivateMessage(@RequestBody MessageDto messageDto) {
        User sender = userRepository.findById(messageDto.getSenderId()).orElseThrow();
        User receiver = userRepository.findById(messageDto.getReceiverId()).orElseThrow();

        Message msg = new Message();
        msg.setSender(sender);
        msg.setReceiver(receiver);
        msg.setContent(messageDto.getContent());
        msg.setTimestamp(LocalDateTime.now());

        messageRepository.save(msg);
        return ResponseEntity.ok("Private message sent.");
    }

    @PostMapping("/group/{groupId}")
    public ResponseEntity<?> sendGroupMessage(@PathVariable Long groupId, @RequestBody MessageDto messageDto) {
        User sender = userRepository.findById(messageDto.getSenderId()).orElseThrow();
        Group group = groupRepository.findById(groupId).orElseThrow();

        Message msg = new Message();
        msg.setSender(sender);
        msg.setGroup(group);
        msg.setContent(messageDto.getContent());
        msg.setTimestamp(LocalDateTime.now());

        messageRepository.save(msg);
        return ResponseEntity.ok("Group message sent.");
    }

    @GetMapping("/user/{userId}")
    public List<Message> getUserMessages(@PathVariable Long userId) {
        return messageRepository.findAll().stream()
                .filter(m -> m.getSender().getId().equals(userId) || 
                             (m.getReceiver() != null && m.getReceiver().getId().equals(userId)))
                .toList();
    }
}

