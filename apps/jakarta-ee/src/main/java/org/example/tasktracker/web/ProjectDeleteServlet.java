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
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Укажите id проекта");
            return;
        }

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

        if (project.isInbox()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().println("Проект «Входящие» удалить нельзя");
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
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Укажите id проекта");
            return;
        }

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

        ProjectService.DeleteResult result = projectService.delete(id);
        if (result == ProjectService.DeleteResult.NOT_FOUND) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Проект не найден");
            return;
        }
        if (result == ProjectService.DeleteResult.PROTECTED) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().println("Проект «Входящие» удалить нельзя");
            return;
        }
        if (result == ProjectService.DeleteResult.DELETED) {
            response.sendRedirect(request.getContextPath() + "/projects");
        }
    }
}
