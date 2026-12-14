package ru.maks.NauJava.web;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ru.maks.NauJava.entity.Task;
import ru.maks.NauJava.entity.TaskStatus;
import ru.maks.NauJava.service.TaskService;

@RestController
@RequestMapping("/api/task")
public class TaskRestController {

    private final TaskService taskService;

    /**
     * @param taskService сервис задач
     */
    @Autowired
    public TaskRestController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<Task> listMyTasks(Principal principal,
                                  @RequestParam(required = false) TaskStatus status,
                                  @RequestParam(required = false) Boolean sortByDeadlineAsc) {
        return taskService.getUserTasks(principal.getName(), status, sortByDeadlineAsc);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task createTask(Principal principal, @RequestBody Task request) {
        return taskService.createTask(
                principal.getName(),
                request.getTitle(),
                request.getDescription(),
                request.getDeadline(),
                request.isNotificationEnabled()
        );
    }

    @PatchMapping("/{id}/status")
    public Task updateStatus(Principal principal,
                             @PathVariable Long id,
                             @RequestParam TaskStatus status) {
        return taskService.updateTaskStatus(id, principal.getName(), status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(Principal principal, @PathVariable Long id) {
        taskService.deleteTask(id, principal.getName());
    }

    @GetMapping("/search-by-status")
    public List<Task> findByStatusAndDate(
            Principal principal,
            @RequestParam TaskStatus status,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        return taskService.getUserTasks(principal.getName(), status, true).stream()
                .filter(t -> t.getDeadline() != null && t.getDeadline().isBefore(date))
                .toList();
    }
}