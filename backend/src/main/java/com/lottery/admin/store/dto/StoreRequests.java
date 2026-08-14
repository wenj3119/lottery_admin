package com.lottery.admin.store.dto;
import com.lottery.admin.store.entity.StoreStatus; import jakarta.validation.constraints.*; import java.util.UUID;
public final class StoreRequests { private StoreRequests(){}
 public record Create(@NotBlank @Size(max=120) String name,@NotBlank @Size(max=40) @Pattern(regexp="^[A-Za-z0-9_-]+$") String code,@Size(max=2000) String description,@Size(max=300) String addressText,@Size(max=80) String contactName,@Size(max=30) String contactPhone){}
 public record Update(@NotBlank @Size(max=120) String name,@Size(max=2000) String description,@Size(max=300) String addressText,@Size(max=80) String contactName,@Size(max=30) String contactPhone){}
 public record Status(@NotNull StoreStatus status){}
 public record Bind(@NotNull UUID userId){}
}
