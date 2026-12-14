package ru.maks.NauJava.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import ru.maks.NauJava.entity.User;
import ru.maks.NauJava.service.UserService;

@Controller
public class RegistrationController {

    private final UserService userService;

    /**
     * @param userService сервис пользователей
     */
    @Autowired
    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Открывает форму регистрации пользователя.
     *
     * @return имя шаблона регистрации
     */
    @GetMapping("/registration")
    public String registration() {
        return "registration";
    }

    /**
     * Регистрирует нового пользователя и перенаправляет на страницу входа.
     *
     * @param user данные нового пользователя
     * @param model модель представления при ошибке валидации
     * @return редирект на {@code /login} либо возврат на форму регистрации
     */
    @PostMapping("/registration")
    public String addUser(User user, Model model) {
        try {
            userService.addUser(user);
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("message", ex.getMessage());
            return "registration";
        }
    }
}