package com.example.wechat.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.wechat.model.Group;
import com.example.wechat.model.User;
import com.example.wechat.repository.GroupRepository;
import com.example.wechat.repository.UserRepository;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    @Autowired private GroupRepository groupRepository;
    @Autowired private UserRepository userRepository;

    @PostMapping("/create")
    public ResponseEntity<?> createGroup(@RequestParam String name, @RequestParam List<Long> memberIds) {
        Group group = new Group();
        group.setName(name);
        List<User> members = userRepository.findAllById(memberIds);
        group.setMembers(members);
        groupRepository.save(group);
        return ResponseEntity.ok("Group created");
    }

    @PostMapping("/{groupId}/add")
    public ResponseEntity<?> addMember(@PathVariable Long groupId, @RequestParam Long userId) {
        Group group = groupRepository.findById(groupId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();
        group.getMembers().add(user);
        groupRepository.save(group);
        return ResponseEntity.ok("User added to group");
    }
}
