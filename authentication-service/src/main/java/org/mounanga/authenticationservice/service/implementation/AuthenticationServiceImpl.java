package org.mounanga.authenticationservice.service.implementation;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.mounanga.authenticationservice.dto.LoginResponseDTO;
import org.mounanga.authenticationservice.entity.User;
import org.mounanga.authenticationservice.exception.UserNotEnabledException;
import org.mounanga.authenticationservice.exception.UserNotFoundException;
import org.mounanga.authenticationservice.repository.UserRepository;
import org.mounanga.authenticationservice.service.AuthenticationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public AuthenticationServiceImpl(UserRepository userRepository, NotificationService notificationService) {
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }


    @Override
    public LoginResponseDTO authenticate(String username) {
        log.info("In authenticate()");
        User user = getUserByUsername(username);
        if(!user.isEnabled()){
            throw new UserNotEnabledException(String.format("User %s is not enabled", username));
        }
        log.info("Authentication successful");
        updateUserLastLoginDate(user);
        return new LoginResponseDTO(user.isPasswordNeedToBeModified());
    }

    private void updateUserLastLoginDate(@NotNull User user) {
        user.setLastLogin(LocalDateTime.now());
        User updatedUser = userRepository.save(user);
        sendNotificationToUser(updatedUser);
    }

    private void sendNotificationToUser(@NotNull User updatedUser) {
        final String subject = "Authentication Successful";
        final String body = String.format("You have just been successfully authenticated at %s", updatedUser.getLastLogin().toString());
        notificationService.send(updatedUser.getEmail(), subject, body);
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> {
            log.error("User not found for the supplied username or email");
            return new UserNotFoundException("User not found");
        });
    }
}
