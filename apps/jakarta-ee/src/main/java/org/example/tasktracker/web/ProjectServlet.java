package org.example.tasktracker.web;

import java.io.IOException;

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
