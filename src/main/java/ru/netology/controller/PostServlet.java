package ru.netology.controller;

import java.io.IOException;
import java.util.Optional;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import ru.netology.model.Post;
import ru.netology.repository.PostRepository;

@WebServlet("/api/posts/*")
public class PostServlet extends HttpServlet {
    private static final String JSON_CONTENT_TYPE = "application/json;charset=UTF-8";
    private static final String POST_NOT_FOUND = "Post is not found";
    private static final String INVALID_ID = "Post id must be a positive integer";
    private static final Gson GSON = new Gson();
    private final PostRepository repository = new PostRepository();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        prepareJsonResponse(response);
        if (path == null || path.equals("/")) {
            GSON.toJson(repository.all(), response.getWriter());
            return;
        }

        Long id = parseId(path, response);
        if (id == null) {
            return;
        }

        Optional<Post> post = repository.getById(id);
        if (post.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, POST_NOT_FOUND);
            return;
        }
        GSON.toJson(post.get(), response.getWriter());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        savePost(request, response);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        savePost(request, response);
    }

    private void savePost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        prepareJsonResponse(response);
        Post post;
        try {
            post = GSON.fromJson(request.getReader(), Post.class);
        } catch (JsonParseException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid JSON body");
            return;
        }
        if (post == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Post body is required");
            return;
        }

        boolean creating = post.getId() == 0;
        Post savedPost;
        try {
            savedPost = repository.save(post);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
            return;
        }
        response.setStatus(creating ? HttpServletResponse.SC_CREATED : HttpServletResponse.SC_OK);
        GSON.toJson(savedPost, response.getWriter());
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        Long id = parseId(path, response);
        if (id == null) {
            return;
        }

        boolean deleteStatus = repository.removeById(id);
        if (deleteStatus) {
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, POST_NOT_FOUND);
        }
    }

    /** Extracts and validates the ID from a servlet path. Returns null after sending a 400 response. */
    private Long parseId(String path, HttpServletResponse response) throws IOException {
        if (path == null || path.equals("/")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, INVALID_ID);
            return null;
        }

        String idPart = path.startsWith("/") ? path.substring(1) : path;
        try {
            long id = Long.parseLong(idPart);
            if (id <= 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, INVALID_ID);
                return null;
            }
            return id;
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, INVALID_ID);
            return null;
        }
    }

    private void prepareJsonResponse(HttpServletResponse response) {
        response.setCharacterEncoding("UTF-8");
        response.setContentType(JSON_CONTENT_TYPE);
    }
}
