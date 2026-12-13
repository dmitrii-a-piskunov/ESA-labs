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

@WebServlet("/projects/delete")
public class ProjectDeleteServlet extends HttpServlet {
    @EJB
    private ProjectService projectService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idParam = request.getParameter("id");

        if (idParam == null) {
            request.setAttribute("errorMessage", "Укажите id проекта");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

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

        if (project.isInbox()) {
            request.setAttribute("errorMessage", "Проект «Входящие» удалить нельзя");
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        request.setAttribute("project", project);
        request.getRequestDispatcher("/WEB-INF/views/project-delete.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String idParam = request.getParameter("id");

        if (idParam == null) {
            request.setAttribute("errorMessage", "Укажите id проекта");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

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

        ProjectService.DeleteResult result = projectService.delete(id);
        if (result == ProjectService.DeleteResult.NOT_FOUND) {
            request.setAttribute("errorMessage", "Проект не найден");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (result == ProjectService.DeleteResult.PROTECTED) {
            request.setAttribute("errorMessage", "Проект «Входящие» удалить нельзя");
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (result == ProjectService.DeleteResult.DELETED) {
            response.sendRedirect(request.getContextPath() + "/projects");
        }
    }
}
