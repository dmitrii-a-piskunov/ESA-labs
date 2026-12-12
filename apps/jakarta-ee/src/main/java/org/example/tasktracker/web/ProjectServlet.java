package org.example.tasktracker.web;

import java.io.IOException;

import org.example.tasktracker.model.Project;
import org.example.tasktracker.service.ProjectService;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/projects")
public class ProjectServlet extends HttpServlet {
    @EJB
    private ProjectService projectService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idParam = request.getParameter("id");

        if (idParam != null) {
            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный id проекта");
                return;
            }

            if (id <= 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "id проекта должен быть положительным");
                return;
            }

            Project project = projectService.findById(id);
            if (project == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Проект не найден");
                return;
            }

            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().println(project.getId() + " - " + project.getName());
            return;
        }

        request.setAttribute("projects", projectService.findAll());
        request.getRequestDispatcher("/WEB-INF/views/projects.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        if (name == null || name.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Название проекта обязательно");
            return;
        }
        projectService.create(name, description);
        response.sendRedirect(request.getContextPath() + "/projects");
    }
}
