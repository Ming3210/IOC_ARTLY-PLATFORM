package com.artly.backend.repository;

import com.artly.backend.model.entity.Follow;
import com.artly.backend.model.entity.FollowId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FollowRepository extends JpaRepository<Follow, FollowId> {
}
