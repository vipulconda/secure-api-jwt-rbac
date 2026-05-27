package com.vipulconda.secureapi.task.dto;

import com.vipulconda.secureapi.task.Task;

public record TaskResponse(Long id, String title, String description, Long ownerId, String ownerEmail) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getOwner().getId(),
                task.getOwner().getEmail());
    }
}
