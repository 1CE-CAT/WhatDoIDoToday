package ru.maks.NauJava.service;

import java.util.Optional;

import ru.maks.NauJava.entity.User;

public interface UserService {

    /**
     * Удаляет пользователя вместе с его задачами и комментариями к ним.
     *
     * @param userId идентификатор пользователя
     */
    void deleteUserAndRelatedData(Long userId);

    /**
     * Ищет пользователя по имени.
     *
     * @param name имя пользователя
     * @return пользователь, если найден
     */
    Optional<User> findByName(String name);

    /**
     * Регистрирует нового пользователя с хэшированием пароля.
     *
     * @param user данные пользователя
     * @return сохранённый пользователь
     */
    User addUser(User user);
}