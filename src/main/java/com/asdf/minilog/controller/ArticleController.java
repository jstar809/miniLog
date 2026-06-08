package com.asdf.minilog.controller;

import com.asdf.minilog.dto.ArticleRequestDto;
import com.asdf.minilog.dto.ArticleResponseDto;
import com.asdf.minilog.security.MiniLongUserDeatils;
import com.asdf.minilog.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/article")
public class ArticleController {
    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @Operation(summary = "포스트 추가 ")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "실폐")
    })
    @PostMapping
    public ResponseEntity<ArticleResponseDto> createArticle(
            @AuthenticationPrincipal MiniLongUserDeatils miniLongUserDeatils,
            @RequestBody ArticleRequestDto articleRequestDto) {

        return ResponseEntity.ok(
                articleService.createArticle(articleRequestDto, miniLongUserDeatils.getUserId()));
    }

    @Operation(summary = "포스트 조회 ")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "실폐")
    })
    @GetMapping("/{articleId}")
    public ResponseEntity<ArticleResponseDto> getArticle(@PathVariable Long articleId) {
        return ResponseEntity.ok(articleService.getArticleById(articleId));
    }

    @Operation(summary = "포스트 수정 ")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "실폐")
    })
    @PutMapping("/{articleId}")
    public ResponseEntity<ArticleResponseDto> updateArtilce(
            @AuthenticationPrincipal MiniLongUserDeatils miniLongUserDeatils,
            @RequestBody ArticleRequestDto articleRequestDto,
            @PathVariable Long articleId) {

        return ResponseEntity.ok(
                articleService.updateArticle(
                        miniLongUserDeatils.getUserId(),
                        articleId,
                        articleRequestDto.getContent()));
    }

    @Operation(summary = "포스트 삭제 ")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "성공"),
        @ApiResponse(responseCode = "404", description = "실폐")
    })
    @DeleteMapping("/{articleId}")
    public ResponseEntity<Void> deleteArticle(
            @AuthenticationPrincipal MiniLongUserDeatils miniLongUserDeatils,
            @PathVariable Long articleId) {
        articleService.deleteArticle(miniLongUserDeatils.getUserId(), articleId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "유저 게시글 조회 ")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "실폐")
    })
    @GetMapping
    public ResponseEntity<List<ArticleResponseDto>> getArticleByUserId(@RequestParam Long userId) {
        return ResponseEntity.ok(articleService.getArticleListByUserId(userId));
    }
}
