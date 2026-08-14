package com.lottery.admin.store.dto;
import com.lottery.admin.store.entity.StoreStatus; import java.time.Instant; import java.util.UUID;
public record StoreDetailResponse(UUID id,String name,String code,String description,String addressText,String contactName,String contactPhone,StoreStatus status,Instant createdAt,Instant updatedAt,long staffCount,long activeStaffCount){}
