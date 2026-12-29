package ru.netology.controller;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.netology.config.JavaConfig;
import ru.netology.exception.NotFoundException;

@WebServlet("/api/posts/*")
public class PostServlet extends HttpServlet {
    private static final String POST_NOT_FOUND = "Post is not found";
    private static final String INVALID_ID = "Post id must be a positive integer";
    private AnnotationConfigApplicationContext context;
    private PostController controller;

    @Override
    public void init() {
        context = new AnnotationConfigApplicationContext(JavaConfig.class);
        controller = context.getBean(PostController.class);
    }

    @Override
    public void destroy() {
        context.close();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        if (path == null || path.equals("/")) {
            controller.all(response);
            return;
        }

        Long id = parseId(path, response);
        if (id == null) {
            return;
        }

        try {
            controller.getById(id, response);
        } catch (NotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, POST_NOT_FOUND);
        }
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
        try {
            controller.save(request.getReader(), response);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        Long id = parseId(path, response);
        if (id == null) {
            return;
        }

        try {
            controller.removeById(id, response);
        } catch (NotFoundException e) {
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

}
