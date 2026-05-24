package com.MoneyFool.project.util;

import com.MoneyFool.project.model.MyUserEntity;
import com.MoneyFool.project.repository.MyUserEntityRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthUtils {
    private final MyUserEntityRepository userRepository;

    public AuthUtils(MyUserEntityRepository userRepository) {
        this.userRepository = userRepository;
    }

    public MyUserEntity getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
}
