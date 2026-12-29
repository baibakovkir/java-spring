package ru.netology.controller;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.springframework.stereotype.Controller;
import ru.netology.model.Post;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Reader;

@Controller
public class PostController {
    private static final String JSON_CONTENT_TYPE = "application/json;charset=UTF-8";
    private static final Gson GSON = new Gson();
    private final PostService service;

    public PostController(PostService service) { this.service = service; }
    public void all(HttpServletResponse response) throws IOException {
        prepareJsonResponse(response); GSON.toJson(service.all(), response.getWriter());
    }
    public void getById(long id, HttpServletResponse response) throws IOException {
        prepareJsonResponse(response); GSON.toJson(service.getById(id), response.getWriter());
    }
    public void save(Reader body, HttpServletResponse response) throws IOException {
        prepareJsonResponse(response);
        final Post post;
        try { post = GSON.fromJson(body, Post.class); }
        catch (JsonParseException e) { response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid JSON body"); return; }
        if (post == null) { response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Post body is required"); return; }
        boolean creating = post.getId() == 0;
        Post saved = service.save(post);
        response.setStatus(creating ? HttpServletResponse.SC_CREATED : HttpServletResponse.SC_OK);
        GSON.toJson(saved, response.getWriter());
    }
    public void removeById(long id, HttpServletResponse response) {
        service.removeById(id); response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
    private void prepareJsonResponse(HttpServletResponse response) {
        response.setCharacterEncoding("UTF-8"); response.setContentType(JSON_CONTENT_TYPE);
    }
}
