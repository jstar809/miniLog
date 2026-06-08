package com.asdf.minilog.controller;

import com.asdf.minilog.dto.FollowerRequestDto;
import com.asdf.minilog.dto.FollowerResponseDto;
import com.asdf.minilog.security.MiniLongUserDeatils;
import com.asdf.minilog.service.FollowerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/follow")
public class FollowerController {
    private final FollowerService followerService;

    public FollowerController(FollowerService followerService) {
        this.followerService = followerService;
    }

    @Operation(summary = "팔로우 ")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "실폐")
    })
    @PostMapping
    public ResponseEntity<FollowerResponseDto> follow(
            @AuthenticationPrincipal MiniLongUserDeatils miniLongUserDeatils,
            @RequestBody FollowerRequestDto dto) {
        return ResponseEntity.ok(
                followerService.follow(miniLongUserDeatils.getUserId(), dto.getFolloweeId()));
    }

    @Operation(summary = "언팔로우 ")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "실폐")
    })
    @DeleteMapping("/{followerId}/{followeeId}")
    public ResponseEntity<Void> unFollow(
            @AuthenticationPrincipal MiniLongUserDeatils miniLongUserDeatils,
            @PathVariable Long followerId,
            @PathVariable Long followeeId) {
        followerService.unFollow(miniLongUserDeatils.getUserId(), followeeId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "팔로잉 목록조회 ")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "실폐")
    })
    @GetMapping("/{followerId}")
    public ResponseEntity<List<FollowerResponseDto>> getFollowList(@PathVariable Long followerId) {
        return ResponseEntity.ok(followerService.getAllFollowList(followerId));
    }
}
