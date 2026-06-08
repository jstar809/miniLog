package com.asdf.minilog.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class User {

    private static PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String userName;

    @Column(nullable = false)
    private String password;

    @CreatedDate
    @Column(nullable = false, updatable = false, name = "create_at")
    private LocalDateTime createAt;

    @LastModifiedDate
    @Column(nullable = false, name = "update_at")
    private LocalDateTime updateAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_role", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<Role> roles;

    @OneToMany(
            mappedBy = "author",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<Article> articles;

    public static UserBuilder builder() {
        return new UserBuilder();
    }

    public void setPassword(String password) {
        this.password = passwordEncoder.encode(password);
    }

    public static class UserBuilder {
        private Long id;
        private String userName;
        private String password;
        private LocalDateTime createAt;
        private LocalDateTime updateAt;
        private List<Article> articles;
        private static PasswordEncoder passwordEncoder = User.passwordEncoder;
        private Set<Role> roles;

        public UserBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public UserBuilder userName(String userName) {
            this.userName = userName;
            return this;
        }

        public UserBuilder password(String password) {
            this.password = password;
            return this;
        }

        public UserBuilder createAt(LocalDateTime createAt) {
            this.createAt = createAt;
            return this;
        }

        public UserBuilder updateAt(LocalDateTime updateAt) {
            this.updateAt = updateAt;
            return this;
        }

        public UserBuilder articles(List<Article> articles) {
            this.articles = articles;
            return this;
        }

        public UserBuilder roles(Set<Role> roles) {
            this.roles = roles;
            return this;
        }

        public User build() {
            User user = new User();
            user.id = this.id;
            user.userName = this.userName;
            user.password = this.password;
            user.createAt = this.createAt;
            user.updateAt = this.updateAt;
            user.articles = this.articles;
            user.roles = this.roles;

            return user;
        }
    }
}
