package com.lottery.admin.voucher.controller;
import com.lottery.admin.common.api.ApiResponse;
import com.lottery.admin.common.web.RequestIdFilter;
import com.lottery.admin.order.dto.OrderDetailResponse;
import com.lottery.admin.voucher.dto.VoucherResponse;
import com.lottery.admin.voucher.service.VoucherService;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import java.time.Duration;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@RestController
public class VoucherController {
    private final VoucherService service; public VoucherController(VoucherService service){this.service=service;}
    @PostMapping(value="/api/v1/staff/orders/{orderId}/voucher",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @PreAuthorize("hasRole('STORE_STAFF')") public ApiResponse<VoucherResponse> upload(@PathVariable UUID orderId,@RequestPart("file") MultipartFile file,@RequestPart(value="description",required=false) @Size(max=200) String description){return ok(service.upload(orderId,file,description));}
    @GetMapping("/api/v1/staff/orders/{orderId}/voucher") @PreAuthorize("hasRole('STORE_STAFF')") public ApiResponse<VoucherResponse> staff(@PathVariable UUID orderId){return ok(service.getForStaff(orderId));}
    @GetMapping(value="/api/v1/staff/orders/{orderId}/voucher/content", produces={MediaType.IMAGE_JPEG_VALUE,MediaType.IMAGE_PNG_VALUE}) @PreAuthorize("hasRole('STORE_STAFF')") public ResponseEntity<Resource> staffContent(@PathVariable UUID orderId){return content(service.staffContent(orderId));}
    @PostMapping("/api/v1/staff/orders/{orderId}/offline-confirmation") @PreAuthorize("hasRole('STORE_STAFF')") public ApiResponse<OrderDetailResponse> offline(@PathVariable UUID orderId){return ok(service.waitOffline(orderId));}
    @PostMapping("/api/v1/staff/orders/{orderId}/complete") @PreAuthorize("hasRole('STORE_STAFF')") public ApiResponse<OrderDetailResponse> complete(@PathVariable UUID orderId){return ok(service.complete(orderId));}
    @GetMapping("/api/v1/orders/{orderId}/voucher") @PreAuthorize("hasRole('USER')") public ApiResponse<VoucherResponse> user(@PathVariable UUID orderId){return ok(service.getForUser(orderId));}
    @GetMapping(value="/api/v1/orders/{orderId}/voucher/content", produces={MediaType.IMAGE_JPEG_VALUE,MediaType.IMAGE_PNG_VALUE}) @PreAuthorize("hasRole('USER')") public ResponseEntity<Resource> userContent(@PathVariable UUID orderId){return content(service.userContent(orderId));}
    private ResponseEntity<Resource> content(VoucherService.VoucherContent content){Resource body=new InputStreamResource(content.stream());return ResponseEntity.ok().contentType(MediaType.parseMediaType(content.contentType())).cacheControl(CacheControl.maxAge(Duration.ofSeconds(60)).cachePrivate()).header("Content-Disposition","inline").body(body);}
    private <T> ApiResponse<T> ok(T data){String id=org.slf4j.MDC.get(RequestIdFilter.MDC_KEY);return ApiResponse.success(data,id==null?ApiResponse.fallbackRequestId():id);}
}
