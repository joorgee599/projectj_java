package com.projectj.projectj_java.app.users.infrastructure.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.projectj.projectj_java.app.users.application.services.UserService;
import com.projectj.projectj_java.app.users.infrastructure.dto.UserDto;
import com.projectj.projectj_java.app.users.infrastructure.mapper.UserMapper;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")

@Tag(name = "User Controller", description = "Controller for user operations")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @Operation(summary = "Get Users", description = "Retrieve a list of users")
    // Define your endpoints here
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful retrieval of users"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "500", description = "Internal server error")

    })

    @GetMapping
    public ResponseEntity<List<UserDto>> getUsers() {
        // Llamar al servicio para obtener los usuarios y mapearlos a DTO
        List<UserDto> users = userService.getUsers()
                .stream()
                .map(userMapper::toDto)
                .toList();

        return ResponseEntity.ok(users);
    }

}
