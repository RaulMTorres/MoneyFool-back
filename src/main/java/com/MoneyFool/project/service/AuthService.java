package com.MoneyFool.project.service;


import com.MoneyFool.project.dto.auth_dtos.*;
import com.MoneyFool.project.exception.*;
import com.MoneyFool.project.model.MyUserEntity;
import com.MoneyFool.project.model.Role;
import com.MoneyFool.project.repository.MyUserEntityRepository;
import com.MoneyFool.project.repository.RoleRepository;
import com.MoneyFool.project.security.JwtService;
import com.MoneyFool.project.util.AuthUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.lang.Nullable;
import java.util.Set;


@Service
public class AuthService {

    private final RoleRepository roleRepository;
    private final MyUserEntityRepository myUserEntityRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PermissionService permissionService;
    private final AuthUtils authUtils;

    public AuthService(RoleRepository roleRepository, MyUserEntityRepository myUserEntityRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService, PermissionService permissionService, AuthUtils authUtils) {
        this.roleRepository = roleRepository;
        this.myUserEntityRepository = myUserEntityRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.permissionService = permissionService;
        this.authUtils = authUtils;
    }

    public AuthResponse login(AuthRequest authRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authRequest.getEmail(),
                            authRequest.getPassword()
                    )
            );
        } catch (BadCredentialsException ex) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        MyUserEntity user = myUserEntityRepository.findByEmail(authRequest.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtService.generateToken(user);

        return new AuthResponse(token);
    }

    public MyUserEntity registerOwner(RegisterRequest req) {
        return register(req, "OWNER", null);
    }

    public MyUserEntity registerUser(RegisterRequest req, Long ownerId) {
        return register(req, "USER", ownerId);
    }

    public MyUserEntityDto getUserById(@PathVariable Long id) {
        MyUserEntity user = myUserEntityRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Set<String> permissions = permissionService.getEffectivePermissions(user);

        MyUserEntityDto dto = new MyUserEntityDto();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setEnabled(user.isEnabled());
        dto.setLocked(user.isLocked());
        dto.setCreated_by(user.getCreated_by());
        dto.setUpdated_by(user.getUpdated_by());
        dto.setEffectivePermissions(permissions);

        return dto;
    }



    public MyUserEntity register(RegisterRequest req,
                                 String roleName,
                                 @Nullable Long ownerId) {

        assertUniqueEmailAndUsername(req.getEmail(), req.getUsername());

        MyUserEntity user = buildBaseUser(req);

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RoleNotFoundException("Role " + roleName + " not found"));

        if (ownerId == null) {
            user = myUserEntityRepository.save(user);
            user.setOwner(user);
        } else {
            MyUserEntity owner = myUserEntityRepository.findById(ownerId)
                    .orElseThrow(() -> new UserNotFoundException("Owner not found"));
            user.setOwner(owner);
            user.setCreated_by(owner.getId());
            user.setUpdated_by(owner.getId());
        }

        return myUserEntityRepository.save(user);
    }


    private void assertUniqueEmailAndUsername(String email, String username) {
        if (myUserEntityRepository.findByEmail(email).isPresent()) {
            throw new DuplicateResourceException("Email is already in use");
        }
        if (myUserEntityRepository.findByUsername(username).isPresent()) {
            throw new DuplicateResourceException("Username is already in use");
        }
    }


    private MyUserEntity buildBaseUser(RegisterRequest req) {
        MyUserEntity user = new MyUserEntity();
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setEnabled(true);
        user.setLocked(false);
        return user;
    }



    public MyUserEntityDto updateUserInfo(Long userId, UpdateUserRequest req) {
        MyUserEntity user = myUserEntityRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        myUserEntityRepository.findByEmail(req.getEmail())
                .filter(u -> !Long.valueOf(u.getId()).equals(userId))
                .ifPresent(u -> { throw new DuplicateResourceException("Email is already in use"); });

        myUserEntityRepository.findByUsername(req.getUsername())
                .filter(u -> !Long.valueOf(u.getId()).equals(userId))
                .ifPresent(u -> { throw new DuplicateResourceException("Username is already in use"); });

        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setUpdated_by(authUtils.getCurrentUser().getId());

        MyUserEntity updatedUser = myUserEntityRepository.save(user);

        MyUserEntityDto dto = new MyUserEntityDto();
        dto.setId(updatedUser.getId());
        dto.setFirstName(updatedUser.getFirstName());
        dto.setLastName(updatedUser.getLastName());
        dto.setUsername(updatedUser.getUsername());
        dto.setEmail(updatedUser.getEmail());
        dto.setEnabled(updatedUser.isEnabled());
        dto.setLocked(updatedUser.isLocked());
        dto.setCreated_by(updatedUser.getCreated_by());
        dto.setUpdated_by(updatedUser.getUpdated_by());

        return dto;
    }

    public void updatePassword(Long userId, UpdatePasswordRequest req) {
        MyUserEntity user = myUserEntityRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        user.setUpdated_by(authUtils.getCurrentUser().getId());

        myUserEntityRepository.save(user);
    }


}
