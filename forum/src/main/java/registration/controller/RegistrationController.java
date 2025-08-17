package registration.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import registration.model.Language;
import registration.model.User;
import registration.repository.UserRepository;

@Controller
public class RegistrationController {

    @Autowired
    private UserRepository userRepository;

    private static final List<String> STATES = Arrays.asList("Maharashtra", "Delhi", "Karnataka", "Uttar Pradesh");

    private static final List<String> LANGUAGE_OPTIONS = Arrays.asList("English", "Hindi", "Spanish", "French");

    @GetMapping("/register")
    public String showForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("states", STATES);
        model.addAttribute("allLanguages", LANGUAGE_OPTIONS);
        return "register";
    }

    @PostMapping("/register")
    @Transactional
    public String submitForm(
            @Valid @ModelAttribute("user") User user,
            BindingResult result,
            @RequestParam(value = "languages", required = false) String[] selectedLanguages,
            Model model,
            RedirectAttributes redirectAttributes) {

        model.addAttribute("states", STATES);
        model.addAttribute("allLanguages", LANGUAGE_OPTIONS);

        if (result.hasErrors()) {
            return "register";
        }

        
        if (user.getId() != null) {
            User existingUser = userRepository.findById(user.getId()).orElse(null);
            if (existingUser != null) {
                existingUser.getLanguages().clear();
                user.setLanguages(existingUser.getLanguages());
            }
        }

        
        List<Language> languages = new ArrayList<>();
        if (selectedLanguages != null) {
            for (String lang : selectedLanguages) {
                Language language = new Language();
                language.setLanguage(lang);
                language.setUser(user);
                languages.add(language);
            }
        }
        user.setLanguages(languages);

        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "User saved successfully!");
        return "redirect:/users";
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(required = false) String keyword, Model model) {
        List<User> users;

        if (keyword != null && !keyword.isBlank()) {
            users = userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword);
            model.addAttribute("keyword", keyword);
        } else {
            users = userRepository.findAll();
        }

        model.addAttribute("users", users);
        return "users";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user ID: " + id));

        model.addAttribute("user", user);
        model.addAttribute("states", STATES);
        model.addAttribute("allLanguages", LANGUAGE_OPTIONS);
        return "register";
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully!");
        return "redirect:/users";
    }
}




