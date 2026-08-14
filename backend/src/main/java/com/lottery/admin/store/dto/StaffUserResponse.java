package com.lottery.admin.store.dto;
import com.lottery.admin.user.entity.*; import java.time.Instant; import java.util.*;
public record StaffUserResponse(UUID id,String username,String nickname,String phone,UserRole role,UserStatus status,UUID boundStoreId,String boundStoreCode,String boundStoreName,Instant createdAt) {}
