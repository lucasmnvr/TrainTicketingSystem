package com.trainticketing.app.service;

import com.trainticketing.app.domain.User;
import com.trainticketing.app.domain.UserType;
import com.trainticketing.app.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService
{
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder)
    {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public User registerUser(User user)
    {
        if (userRepository.existsByEmail(user.getEmail()))
        {
            throw new RuntimeException("Email is already in use!");
        }
        user.setUserType(UserType.REGISTERED);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
    public User login(String email, String password)
    {
        User aux=userRepository.findByEmail(email).orElseThrow(()->new RuntimeException("Invalid username or password"));
        if (passwordEncoder.matches(password,aux.getPassword()))
        {
            return aux;
        }
        else throw new RuntimeException("Invalid username or password");
    }
}
