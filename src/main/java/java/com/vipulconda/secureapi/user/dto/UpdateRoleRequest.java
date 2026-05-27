package com.vipulconda.secureapi.user.dto;

import com.vipulconda.secureapi.user.Role;

import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(@NotNull Role role) {}
