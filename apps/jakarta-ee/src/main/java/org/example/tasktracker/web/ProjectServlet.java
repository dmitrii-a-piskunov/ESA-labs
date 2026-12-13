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
                request.setAttribute("errorMessage", "Некорректный id проекта");
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            if (id <= 0) {
                request.setAttribute("errorMessage", "id проекта должен быть положительным");
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Project project = projectService.findById(id);
            if (project == null) {
                request.setAttribute("errorMessage", "Проект не найден");
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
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
            request.setAttribute("errorMessage", "Название проекта обязательно");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        projectService.create(name, description);
        response.sendRedirect(request.getContextPath() + "/projects");
    }
}
