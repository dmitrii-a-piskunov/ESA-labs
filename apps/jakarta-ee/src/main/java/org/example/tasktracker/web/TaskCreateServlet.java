package org.example.tasktracker.web;

import java.io.IOException;

import org.example.tasktracker.model.Project;
import org.example.tasktracker.service.ProjectService;
import org.example.tasktracker.service.TaskService;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/tasks/new")
public class TaskCreateServlet extends HttpServlet {
    @EJB
    private ProjectService projectService;
    @EJB
    private TaskService taskService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String projectIdParam = request.getParameter("projectId");
        
        if (projectIdParam == null) {
            request.setAttribute("errorMessage", "Укажите id проекта");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int projectId;
        try {
            projectId = Integer.parseInt(projectIdParam);
        } catch (NumberFormatException e) {
            request.setAttribute("errorMessage", "Некорректный id проекта");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        if (projectId <= 0) {
            request.setAttribute("errorMessage", "id проекта должен быть положительным");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Project project = projectService.findById(projectId);
        if (project == null) {
            request.setAttribute("errorMessage", "Проект не найден");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        request.setAttribute("project", project);
        request.getRequestDispatcher("/WEB-INF/views/task-new.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");
        String projectIdParam = request.getParameter("projectId");
        
        if (projectIdParam == null) {
            request.setAttribute("errorMessage", "Укажите id проекта");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int projectId;
        try {
            projectId = Integer.parseInt(projectIdParam);
        } catch (NumberFormatException e) {
            request.setAttribute("errorMessage", "Некорректный id проекта");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        if (projectId <= 0) {
            request.setAttribute("errorMessage", "id проекта должен быть положительным");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String name = request.getParameter("name");
        String description = request.getParameter("description");

        if (name == null || name.isBlank()) {
            request.setAttribute("errorMessage", "Название задачи обязательно");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        boolean created = taskService.create(projectId, name, description);
        if (!created) {
            request.setAttribute("errorMessage", "Проект не найден");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/tasks?projectId=" + projectId);
    }
}
