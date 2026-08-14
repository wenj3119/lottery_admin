package com.lottery.admin.store.entity;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="store_staff", uniqueConstraints=@UniqueConstraint(name="uk_store_staff_store_user",columnNames={"store_id","user_id"}))
public class StoreStaffEntity { @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id; @Column(name="store_id",nullable=false) private UUID storeId; @Column(name="user_id",nullable=false) private UUID userId; @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private StoreStaffStatus status; @Column(nullable=false) private Instant createdAt; @Column(nullable=false) private Instant updatedAt; @Version @Column(nullable=false) private Long version;
 @PrePersist void create(){if(createdAt==null)createdAt=Instant.now();if(updatedAt==null)updatedAt=createdAt;if(status==null)status=StoreStaffStatus.ACTIVE;} @PreUpdate void update(){updatedAt=Instant.now();}
 public UUID getId(){return id;} public UUID getStoreId(){return storeId;} public void setStoreId(UUID v){storeId=v;} public UUID getUserId(){return userId;} public void setUserId(UUID v){userId=v;} public StoreStaffStatus getStatus(){return status;} public void setStatus(StoreStaffStatus v){status=v;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;} public Long getVersion(){return version;}
}
