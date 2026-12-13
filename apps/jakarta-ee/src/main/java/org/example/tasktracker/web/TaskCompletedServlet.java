package org.example.tasktracker.web;

import java.io.IOException;

import org.example.tasktracker.service.TaskService;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/tasks/completed")
public class TaskCompletedServlet extends HttpServlet {
    @EJB
    private TaskService taskService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String idParam = request.getParameter("id");
        String completedParam = request.getParameter("completed");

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

        if (!"true".equals(completedParam) && !"false".equals(completedParam)) {
            request.setAttribute("errorMessage", "Некорректный статус задачи");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        boolean completed = "true".equals(completedParam);

        Integer projectId = taskService.updateCompleted(id, completed);

        if (projectId == null) {
            request.setAttribute("errorMessage", "Задача не найдена");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/tasks?projectId=" + projectId);
    }
}
