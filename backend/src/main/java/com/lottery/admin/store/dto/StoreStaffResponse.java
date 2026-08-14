package com.lottery.admin.store.dto;
import com.lottery.admin.store.entity.StoreStaffStatus; import java.time.Instant; import java.util.UUID;
public record StoreStaffResponse(UUID id,UUID userId,String username,String nickname,String phone,StoreStaffStatus status,Instant boundAt,UUID boundStoreId,String boundStoreName){}
