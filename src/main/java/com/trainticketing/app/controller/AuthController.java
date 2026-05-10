package com.trainticketing.app.controller;

import com.trainticketing.app.domain.User;
import com.trainticketing.app.repository.UserRepository;
import com.trainticketing.app.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static com.trainticketing.app.domain.UserType.REGISTERED;

@Controller
public class AuthController
{
    private UserService userService;
    private UserRepository userRepository;
    public AuthController(UserService userService, UserRepository userRepository)
    {
        this.userService = userService;
        this.userRepository = userRepository;
    }
    @GetMapping("/register")
    public String register()
    {
        return "register";
    }
    @GetMapping("/login")
    public String login() {
        return "login";
    }
    @PostMapping("/register")
    public String processRegistration(@RequestParam String name, @RequestParam String email, @RequestParam String password)
    {
        if (userRepository.findByEmail(email).isPresent()) return "redirect:/register?error=Email already in use!";
        User user = new User(name, email, password, REGISTERED);
        userService.registerUser(user);
        return "redirect:/login?success=Registration successful! Please login.";
    }
}
