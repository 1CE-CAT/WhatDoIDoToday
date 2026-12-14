package ru.maks.NauJava.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import ru.maks.NauJava.entity.Task;
import ru.maks.NauJava.entity.TaskStatus;

public interface TaskService {

    /**
     * @param username имя текущего пользователя
     * @param status фильтр по статусу (если {@code null}, берутся все статусы)
     * @param sortByDeadlineAsc если {@code true}, сортирует по возрастанию дедлайна; если {@code false}, по убыванию; если {@code null}, без доп. сортировки
     * @return список задач пользователя
     */
    List<Task> getUserTasks(String username, TaskStatus status, Boolean sortByDeadlineAsc);

    /**
     * @param taskId идентификатор задачи
     * @param username имя текущего пользователя
     * @return задача, если найдена и принадлежит пользователю
     */
    Optional<Task> getUserTaskById(Long taskId, String username);

    /**
     * @param username имя текущего пользователя
     * @param title заголовок задачи
     * @param description описание задачи
     * @param deadline срок выполнения
     * @param notificationEnabled включены ли оповещения по дедлайну
     * @return сохранённая задача
     */
    Task createTask(String username,
                    String title,
                    String description,
                    LocalDateTime deadline,
                    boolean notificationEnabled);

    /**
     * @param taskId идентификатор задачи
     * @param username имя текущего пользователя
     * @param title новый заголовок
     * @param description новое описание
     * @param status новый статус
     * @param deadline новый дедлайн
     * @param notificationEnabled флаг оповещений
     * @return обновлённая задача
     */
    Task updateTask(Long taskId,
                    String username,
                    String title,
                    String description,
                    TaskStatus status,
                    LocalDateTime deadline,
                    boolean notificationEnabled);

    /**
     * @param taskId идентификатор задачи
     * @param username имя текущего пользователя
     * @param status новый статус
     * @return обновлённая задача
     */
    Task updateTaskStatus(Long taskId, String username, TaskStatus status);

    /**
     * @param taskId идентификатор задачи
     * @param username имя текущего пользователя
     */
    void deleteTask(Long taskId, String username);
}