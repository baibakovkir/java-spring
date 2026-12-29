package ru.netology.repository;

import ru.netology.model.Post;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PostRepository {
    private final Map<Long, Post> posts = new HashMap<>();
    private long nextId = 1;

    public synchronized List<Post> all() {
        return new ArrayList<>(posts.values());
    }

    public synchronized Optional<Post> getById(long id) {
        return Optional.ofNullable(posts.get(id));
    }

    public synchronized Post save(Post post) {
        if (post.getId() == 0) {
            post.setId(nextId++);
            posts.put(post.getId(), post);
            return post;
        }

        if (!posts.containsKey(post.getId())) {
            throw new IllegalArgumentException("Post with id " + post.getId() + " does not exist");
        }
        posts.put(post.getId(), post);
        return post;
    }

    public synchronized boolean removeById(long id) {
        return posts.remove(id) != null;
    }
}
