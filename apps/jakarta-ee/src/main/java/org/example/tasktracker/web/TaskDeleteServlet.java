package org.example.tasktracker.web;

import java.io.IOException;

import org.example.tasktracker.model.Task;
import org.example.tasktracker.service.TaskService;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/tasks/delete")
public class TaskDeleteServlet extends HttpServlet {
    @EJB
    private TaskService taskService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idParam = request.getParameter("id");

        if (idParam == null) {
            request.setAttribute("errorMessage", "Укажите id задачи");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            request.setAttribute("errorMessage", "Некорректный id задачи");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        if (id <= 0) {
            request.setAttribute("errorMessage", "id задачи должен быть положительным");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Task task = taskService.findById(id);
        if (task == null) {
            request.setAttribute("errorMessage", "Задача не найдена");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        request.setAttribute("projectId", task.getProject().getId());

        request.setAttribute("task", task);
        request.getRequestDispatcher("/WEB-INF/views/task-delete.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String idParam = request.getParameter("id");

        if (idParam == null) {
            request.setAttribute("errorMessage", "Укажите id задачи");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            request.setAttribute("errorMessage", "Некорректный id задачи");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        if (id <= 0) {
            request.setAttribute("errorMessage", "id задачи должен быть положительным");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Integer projectId = taskService.delete(id);

        if (projectId == null) {
            request.setAttribute("errorMessage", "Задача не найдена");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/tasks?projectId=" + projectId);
    }
}
