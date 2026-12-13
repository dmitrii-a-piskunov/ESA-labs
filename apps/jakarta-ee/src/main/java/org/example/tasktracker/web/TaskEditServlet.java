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

@WebServlet("/tasks/edit")
public class TaskEditServlet extends HttpServlet {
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

        request.setAttribute("task", task);
        request.getRequestDispatcher("/WEB-INF/views/task-edit.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");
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

        String name = request.getParameter("name");
        String description = request.getParameter("description");

        if (name == null || name.isBlank()) {
            request.setAttribute("errorMessage", "Название задачи обязательно");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String completedParam = request.getParameter("completed");

        if (completedParam != null && !"true".equals(completedParam)) {
            request.setAttribute("errorMessage", "Некорректное значение поля «Выполнена»");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        boolean completed = "true".equals(completedParam);

        Integer projectId = taskService.update(id, name, description, completed);

        if (projectId == null) {
            request.setAttribute("errorMessage", "Задача не найдена");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/tasks?projectId=" + projectId);
    }
}
