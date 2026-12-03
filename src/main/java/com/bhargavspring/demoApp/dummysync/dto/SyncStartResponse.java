package com.bhargavspring.demoApp.dummysync.dto;

/** Small response returned after the manual Temporal workflow start is accepted. */
public record SyncStartResponse(String workflowId, String message) {
}
