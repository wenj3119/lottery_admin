package com.lottery.admin.store.dto;
import jakarta.validation.constraints.*; import java.util.UUID;
public record StaffUserRequest(@NotBlank @Size(min=3,max=50) @Pattern(regexp="^[A-Za-z0-9_]+$") String username,@NotBlank @Pattern(regexp="^1[3-9]\\d{9}$") String phone,@NotBlank @Size(min=8,max=72) @Pattern(regexp="^(?=.*[A-Za-z])(?=.*\\d).+$") String password,@Size(max=80) String nickname,@NotNull UUID storeId) {}
