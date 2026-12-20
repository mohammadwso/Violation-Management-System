package com.example.violationmanagementsystem.dto.message;

public sealed interface ViolationMessage permits CctvViolationMessage, VimViolationMessage {

    String eventId();
}
