package org.mounanga.authenticationservice.web;

import org.mounanga.authenticationservice.dto.*;
import org.mounanga.authenticationservice.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','SUPER_ADMIN')")
    @PostMapping("/create")
    public UserResponseDTO createUser(@RequestBody UserRequestDTO dto) {
        return userService.createUser(dto);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','SUPER_ADMIN')")
    @PutMapping("/update/{id}")
    public UserResponseDTO updateUser(@PathVariable String id, @RequestBody UserRequestDTO dto) {
        return userService.updateUser(id, dto);
    }

    @PreAuthorize("hasAnyAuthority('USER','ADMIN','SUPER_ADMIN')")
    @PostMapping("/pwd")
    public UserResponseDTO updatePassword(@RequestBody UpdatePasswordRequestDTO dto, JwtAuthenticationToken authentication) {
        return userService.updatePassword(authentication.getName(), dto);
    }

    @PreAuthorize("hasAnyAuthority('USER','ADMIN','SUPER_ADMIN')")
    @GetMapping("/status/{id}")
    public UserResponseDTO updateStatus(@PathVariable String id) {
        return userService.updateUserStatus(id);
    }



    @PreAuthorize("hasAnyAuthority('ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/delete/{id}")
    public void deleteUserById(@PathVariable String id) {
        userService.deleteUserById(id);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','SUPER_ADMIN')")
    @PostMapping("/roles/add")
    public UserResponseDTO addRoleToUser(@RequestBody UserRoleRequestDTO dto) {
        return userService.addRoleToUser(dto);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','SUPER_ADMIN')")
    @PostMapping("/roles/remove")
    public UserResponseDTO removeRoleFromUser(@RequestBody UserRoleRequestDTO dto) {
        return userService.removeRoleFromUser(dto);
    }

    @PreAuthorize("hasAnyAuthority('USER','ADMIN','SUPER_ADMIN')")
    @GetMapping("/get/{id}")
    public UserResponseDTO getUserById(@PathVariable String id) {
        return userService.getUserById(id);
    }

    @PreAuthorize("hasAnyAuthority('USER','ADMIN','SUPER_ADMIN')")
    @GetMapping("/profile")
    public UserResponseDTO getUserByUsername(JwtAuthenticationToken authentication) {
        return userService.getUserByUsername(authentication.getName());
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','SUPER_ADMIN')")
    @GetMapping("/all")
    public PageResponseDTO<UserResponseDTO> getAllUsers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return userService.getAllUsers(page, size);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','SUPER_ADMIN')")
    @GetMapping("/search")
    public PageResponseDTO<UserResponseDTO> searchUsers(@RequestParam(defaultValue = " ") String query,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        return userService.searchUsers(query, page, size);
    }
}
