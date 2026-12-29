package ru.netology.repository;

import org.springframework.stereotype.Repository;
import ru.netology.model.Post;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryPostRepository implements PostRepository {
    private final Map<Long, Post> posts = new HashMap<>();
    private long nextId = 1;

    @Override
    public synchronized List<Post> all() { return new ArrayList<>(posts.values()); }

    @Override
    public synchronized Optional<Post> getById(long id) { return Optional.ofNullable(posts.get(id)); }

    @Override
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

    @Override
    public synchronized boolean removeById(long id) { return posts.remove(id) != null; }
}
