package org.example.tasktracker.web;

import java.io.IOException;
import java.util.List;

import org.example.tasktracker.model.Project;
import org.example.tasktracker.model.Task;
import org.example.tasktracker.service.ProjectService;
import org.example.tasktracker.service.TaskService;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/tasks")
public class TaskServlet extends HttpServlet {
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

        List<Task> tasks = taskService.findByProjectId(projectId);

        request.setAttribute("project", project);
        request.setAttribute("tasks", tasks);
        request.setAttribute("projects", projectService.findAll());
        request.getRequestDispatcher("/WEB-INF/views/tasks.jsp")
                .forward(request, response);
    }
}
