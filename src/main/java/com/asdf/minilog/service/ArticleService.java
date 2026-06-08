package com.asdf.minilog.service;

import com.asdf.minilog.dto.ArticleRequestDto;
import com.asdf.minilog.dto.ArticleResponseDto;
import com.asdf.minilog.entity.Article;
import com.asdf.minilog.entity.User;
import com.asdf.minilog.exception.ArticleNotFoundException;
import com.asdf.minilog.exception.NotAuthorizedException;
import com.asdf.minilog.exception.UserNotFoundException;
import com.asdf.minilog.repository.ArticleRepository;
import com.asdf.minilog.repository.UserRepository;
import com.asdf.minilog.util.EntityDtoMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(isolation = Isolation.REPEATABLE_READ)
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;

    public ArticleService(ArticleRepository articleRepository, UserRepository userRepository) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
    }

    public ArticleResponseDto createArticle(ArticleRequestDto dto, Long userId) {

        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() -> new UserNotFoundException("해당 아이디를 가진 사용자가 없습니다"));

        Article article = Article.builder().author(user).content(dto.getContent()).build();

        return EntityDtoMapper.toDto(articleRepository.save(article));
    }

    public void deleteArticle(Long authorId, Long articleId) {
        Article article =
                articleRepository
                        .findById(articleId)
                        .orElseThrow(() -> new ArticleNotFoundException("게시글이 없습니다"));

        if (!authorId.equals(article.getAuthor().getId())) {
            throw new NotAuthorizedException("게시글 작성자만 삭제할 수 있습니다");
        }

        articleRepository.deleteById(articleId);
    }

    public ArticleResponseDto updateArticle(Long authorId, Long articleId, String content) {
        Article article =
                articleRepository
                        .findById(articleId)
                        .orElseThrow(() -> new UserNotFoundException("해당 아이디를 가진 사용자가 없습니다"));

        if (!authorId.equals(article.getAuthor().getId())) {
            throw new NotAuthorizedException("게시글 작성자만 수정할 수 있습니다");
        }
        article.setContent(content);

        return EntityDtoMapper.toDto(articleRepository.save(article));
    }

    @Transactional(readOnly = true)
    public ArticleResponseDto getArticleById(Long articleId) {
        Article article =
                articleRepository
                        .findById(articleId)
                        .orElseThrow(() -> new ArticleNotFoundException("게시글을 찾을수 없습니다"));

        return EntityDtoMapper.toDto(article);
    }

    @Transactional(readOnly = true)
    public List<ArticleResponseDto> getFeedListByFollowId(Long userId) {
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() -> new UserNotFoundException("사용자를 찾을수 없습니다"));

        var feedList = articleRepository.findAllByFollowrId(user.getId());

        return feedList.stream().map(EntityDtoMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ArticleResponseDto> getArticleListByUserId(Long userId) {
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() -> new UserNotFoundException("사용자를 찾을수 없습니다"));

        return articleRepository.findAllByAuthorId(userId).stream()
                .map(EntityDtoMapper::toDto)
                .toList();
    }
}
