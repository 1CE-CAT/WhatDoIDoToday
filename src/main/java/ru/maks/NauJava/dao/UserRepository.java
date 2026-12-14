package ru.maks.NauJava.dao;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import ru.maks.NauJava.entity.User;

@RepositoryRestResource(path = "User")
public interface UserRepository extends CrudRepository<User, Long> {

    /**
     * Ищет пользователя по имени.
     *
     * @param name имя пользователя
     * @return пользователь, если найден
     */
    Optional<User> findByName(String name);

    /**
     * Проверяет существование пользователя с указанным именем.
     *
     * @param name имя пользователя
     * @return {@code true}, если пользователь существует
     */
    boolean existsByName(String name);
}