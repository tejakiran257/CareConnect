package com.careconnect.dto;

public record ApiResponse<T>(T data, String message) {}
