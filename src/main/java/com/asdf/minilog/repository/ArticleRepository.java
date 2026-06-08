package com.asdf.minilog.repository;

import com.asdf.minilog.entity.Article;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findAllByAuthorId(Long authorId);

    @Query(
            "SELECT a FROM "
                    + "Article a "
                    + " join a.author u  "
                    + " join Follow f "
                    + "on u.id = f.followee.id"
                    + " where f.follower.id = :authorId "
                    + "order by a.createdAt desc ")
    List<Article> findAllByFollowrId(@Param("authorId") Long authorId);
}
