package ru.maks.NauJava.web;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ru.maks.NauJava.entity.TaskStatus;
import ru.maks.NauJava.service.NotificationService;
import ru.maks.NauJava.service.TaskService;

@Controller
@RequestMapping("/view")
public class TaskViewController {

    private final TaskService taskService;
    private final NotificationService notificationService;

    /**
     * @param taskService сервис задач
     * @param notificationService сервис оповещений
     */
    @Autowired
    public TaskViewController(TaskService taskService, NotificationService notificationService) {
        this.taskService = taskService;
        this.notificationService = notificationService;
    }

    /**
     * Отображает список задач и оповещений текущего пользователя.
     *
     * @param principal текущий авторизованный пользователь
     * @param status фильтр по статусу
     * @param sortDeadline направление сортировки по дедлайну ("asc" / "desc")
     * @param editTaskId идентификатор редактируемой задачи (опционально)
     * @param model модель представления
     * @return имя шаблона списка задач
     */
    @GetMapping("/task")
    public String taskList(Principal principal,
                           @RequestParam(required = false) TaskStatus status,
                           @RequestParam(required = false) String sortDeadline,
                           @RequestParam(required = false) Long editTaskId,
                           Model model) {
        String username = principal.getName();
        Boolean sortAsc = null;
        if ("asc".equalsIgnoreCase(sortDeadline)) {
            sortAsc = true;
        } else if ("desc".equalsIgnoreCase(sortDeadline)) {
            sortAsc = false;
        }

        model.addAttribute("username", username);
        model.addAttribute("tasks", taskService.getUserTasks(username, status, sortAsc));
        model.addAttribute("notifications", notificationService.getUserNotifications(username));
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("sortDeadline", sortDeadline);

        if (editTaskId != null) {
            taskService.getUserTaskById(editTaskId, username)
                    .ifPresent(task -> model.addAttribute("editingTask", task));
        }

        return "task";
    }

    /**
     * Создаёт новую задачу для текущего пользователя.
     *
     * @param principal текущий авторизованный пользователь
     * @param title заголовок задачи
     * @param description описание задачи
     * @param deadline дедлайн задачи
     * @param notificationEnabled флаг включения оповещений по дедлайну
     * @param redirectAttributes атрибуты редиректа
     * @return редирект на список задач
     */
    @PostMapping("/task/create")
    public String createTask(Principal principal,
                             @RequestParam String title,
                             @RequestParam(required = false) String description,
                             @RequestParam(required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime deadline,
                             @RequestParam(defaultValue = "false") boolean notificationEnabled,
                             RedirectAttributes redirectAttributes) {
        try {
            taskService.createTask(principal.getName(), title, description, deadline, notificationEnabled);
            redirectAttributes.addFlashAttribute("successMessage", "Задача создана");
        } catch (IllegalArgumentException | NoSuchElementException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/view/task";
    }

    /**
     * Обновляет параметры существующей задачи пользователя.
     *
     * @param principal текущий авторизованный пользователь
     * @param id идентификатор задачи
     * @param title заголовок задачи
     * @param description описание задачи
     * @param status статус задачи
     * @param deadline дедлайн задачи
     * @param notificationEnabled флаг оповещений
     * @param redirectAttributes атрибуты редиректа
     * @return редирект на список задач
     */
    @PostMapping("/task/{id}/update")
    public String updateTask(Principal principal,
                             @PathVariable Long id,
                             @RequestParam String title,
                             @RequestParam(required = false) String description,
                             @RequestParam TaskStatus status,
                             @RequestParam(required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime deadline,
                             @RequestParam(defaultValue = "false") boolean notificationEnabled,
                             RedirectAttributes redirectAttributes) {
        try {
            taskService.updateTask(id, principal.getName(), title, description, status, deadline, notificationEnabled);
            redirectAttributes.addFlashAttribute("successMessage", "Задача обновлена");
        } catch (IllegalArgumentException | NoSuchElementException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/view/task";
    }

    /**
     * Обновляет статус задачи.
     *
     * @param principal текущий авторизованный пользователь
     * @param id идентификатор задачи
     * @param status новый статус
     * @param redirectAttributes атрибуты редиректа
     * @return редирект на список задач
     */
    @PostMapping("/task/{id}/status")
    public String updateStatus(Principal principal,
                               @PathVariable Long id,
                               @RequestParam TaskStatus status,
                               RedirectAttributes redirectAttributes) {
        try {
            taskService.updateTaskStatus(id, principal.getName(), status);
            redirectAttributes.addFlashAttribute("successMessage", "Статус задачи обновлён");
        } catch (NoSuchElementException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/view/task";
    }

    /**
     * Удаляет задачу пользователя.
     *
     * @param principal текущий авторизованный пользователь
     * @param id идентификатор задачи
     * @param redirectAttributes атрибуты редиректа
     * @return редирект на список задач
     */
    @PostMapping("/task/{id}/delete")
    public String deleteTask(Principal principal,
                             @PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        try {
            taskService.deleteTask(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Задача удалена");
        } catch (NoSuchElementException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/view/task";
    }

    /**
     * Отмечает оповещение пользователя как прочитанное.
     *
     * @param principal текущий авторизованный пользователь
     * @param id идентификатор оповещения
     * @param redirectAttributes атрибуты редиректа
     * @return редирект на список задач
     */
    @PostMapping("/notification/{id}/read")
    public String markNotificationAsRead(Principal principal,
                                         @PathVariable Long id,
                                         RedirectAttributes redirectAttributes) {
        try {
            notificationService.markAsRead(id, principal.getName());
        } catch (NoSuchElementException | SecurityException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/view/task";
    }
}