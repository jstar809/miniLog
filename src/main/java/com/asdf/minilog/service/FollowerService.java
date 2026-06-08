package com.asdf.minilog.service;

import com.asdf.minilog.dto.FollowerResponseDto;
import com.asdf.minilog.entity.Follow;
import com.asdf.minilog.entity.User;
import com.asdf.minilog.exception.UserNotFoundException;
import com.asdf.minilog.repository.FollowerRepository;
import com.asdf.minilog.repository.UserRepository;
import com.asdf.minilog.util.EntityDtoMapper;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
public class FollowerService {
    private final UserRepository userRepository;
    private final FollowerRepository followerRepository;

    public FollowerService(UserRepository userRepository, FollowerRepository followerRepository) {
        this.userRepository = userRepository;
        this.followerRepository = followerRepository;
    }

    public FollowerResponseDto follow(Long followerId, Long followeeId) {
        if (followerId.equals(followeeId)) throw new IllegalArgumentException("자기 자신을 팔로우 할수 없습니다");

        User followerUser =
                userRepository
                        .findById(followerId)
                        .orElseThrow(() -> new UserNotFoundException("팔로우 아이디가 없습니다"));

        User followeeUser =
                userRepository
                        .findById(followeeId)
                        .orElseThrow(() -> new UserNotFoundException("팔로위 아이디가 없습니다"));

        Follow follow =
                followerRepository.save(
                        EntityDtoMapper.toEntity(followerUser.getId(), followeeUser.getId()));

        return EntityDtoMapper.toDto(follow);
    }

    public void unFollow(Long followerId, Long followeeId) {
        Optional<Follow> follow =
                Optional.ofNullable(
                        followerRepository
                                .findByFollowerIdAndFolloweeId(followerId, followeeId)
                                .orElseThrow(() -> new UserNotFoundException("팔로우 목록을 찾을수 없습니다")));

        followerRepository.delete(follow.get());
    }

    @Transactional(readOnly = true)
    public List<FollowerResponseDto> getAllFollowList(Long userId) {
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() -> new UserNotFoundException("유저가 없습니다"));

        return followerRepository.findByFollowerId(userId).stream()
                .map(EntityDtoMapper::toDto)
                .toList();
    }
}
