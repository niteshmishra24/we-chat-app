package com.example.wechat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.wechat.model.Group;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
}
