package com.lottery.admin.voucher.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "order_vouchers", uniqueConstraints = @UniqueConstraint(name = "uk_order_vouchers_order_id", columnNames = "order_id"))
public class OrderVoucherEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="order_id", nullable=false, unique=true) private UUID orderId;
    @Column(name="original_object_key", nullable=false, length=500) private String originalObjectKey;
    @Column(name="watermarked_object_key", nullable=false, length=500) private String watermarkedObjectKey;
    @Column(name="original_file_name", length=255) private String originalFileName;
    @Column(name="content_type", nullable=false, length=80) private String contentType;
    @Column(name="file_size", nullable=false) private Long fileSize;
    @Column(name="image_width", nullable=false) private Integer imageWidth;
    @Column(name="image_height", nullable=false) private Integer imageHeight;
    @Column(nullable=false, length=64) private String sha256;
    @Column(name="uploaded_by", nullable=false) private UUID uploadedBy;
    @Column(name="uploaded_at", nullable=false) private Instant uploadedAt;
    @Column(length=200) private String description;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;
    @Version @Column(nullable=false) private Long version;
    @PrePersist void create(){ if(createdAt==null) createdAt=Instant.now(); if(updatedAt==null) updatedAt=createdAt; if(version==null) version=0L; }
    @PreUpdate void update(){updatedAt=Instant.now();}
    public UUID getId(){return id;} public UUID getOrderId(){return orderId;} public void setOrderId(UUID v){orderId=v;}
    public String getOriginalObjectKey(){return originalObjectKey;} public void setOriginalObjectKey(String v){originalObjectKey=v;} public String getWatermarkedObjectKey(){return watermarkedObjectKey;} public void setWatermarkedObjectKey(String v){watermarkedObjectKey=v;}
    public String getOriginalFileName(){return originalFileName;} public void setOriginalFileName(String v){originalFileName=v;} public String getContentType(){return contentType;} public void setContentType(String v){contentType=v;} public Long getFileSize(){return fileSize;} public void setFileSize(Long v){fileSize=v;}
    public Integer getImageWidth(){return imageWidth;} public void setImageWidth(Integer v){imageWidth=v;} public Integer getImageHeight(){return imageHeight;} public void setImageHeight(Integer v){imageHeight=v;} public String getSha256(){return sha256;} public void setSha256(String v){sha256=v;}
    public UUID getUploadedBy(){return uploadedBy;} public void setUploadedBy(UUID v){uploadedBy=v;} public Instant getUploadedAt(){return uploadedAt;} public void setUploadedAt(Instant v){uploadedAt=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;} public Long getVersion(){return version;}
}
