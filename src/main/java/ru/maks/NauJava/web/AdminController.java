package ru.maks.NauJava.web;

import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ru.maks.NauJava.dao.UserRepository;
import ru.maks.NauJava.entity.User;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final UserRepository userRepository;

    /**
     * @param userRepository репозиторий пользователей
     */
    @Autowired
    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Открывает страницу управления пользователями для администратора.
     *
     * @param model модель представления
     * @return имя шаблона админ-панели
     */
    @GetMapping("/users")
    public String usersPage(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin";
    }

    /**
     * Переключает статус блокировки пользователя.
     *
     * @param id идентификатор пользователя
     * @param redirectAttributes атрибуты редиректа для сообщений
     * @return редирект на список пользователей
     */
    @PostMapping("/users/{id}/toggle-block")
    public String toggleUserBlock(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new NoSuchElementException("Пользователь не найден: " + id));
            user.setBlocked(!user.isBlocked());
            userRepository.save(user);
            log.info("Администратор изменил статус блокировки пользователя id={} ('{}') на blocked={}",
                    user.getId(), user.getName(), user.isBlocked());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    user.isBlocked() ? "Пользователь заблокирован" : "Пользователь разблокирован"
            );
        } catch (NoSuchElementException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}