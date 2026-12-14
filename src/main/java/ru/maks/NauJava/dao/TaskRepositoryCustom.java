package ru.maks.NauJava.dao;

import java.time.LocalDateTime;
import java.util.List;

import ru.maks.NauJava.entity.Task;
import ru.maks.NauJava.entity.TaskStatus;

public interface TaskRepositoryCustom {

    /**
     * Находит задачи с указанным статусом и дедлайном раньше заданной даты через Criteria API.
     *
     * @param status статус задачи
     * @param date граничная дата и время дедлайна
     * @return список подходящих задач
     */
    List<Task> findByStatusAndDeadlineBefore(TaskStatus status, LocalDateTime date);

    /**
     * Находит задачи пользователя по имени через Criteria API.
     *
     * @param userName имя пользователя
     * @return список задач пользователя
     */
    List<Task> findByUserName(String userName);
}