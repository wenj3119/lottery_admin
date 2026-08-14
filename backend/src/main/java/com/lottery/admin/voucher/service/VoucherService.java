package com.lottery.admin.voucher.service;

import com.lottery.admin.common.exception.*;
import com.lottery.admin.order.dto.OrderDetailResponse;
import com.lottery.admin.order.entity.OrderEntity;
import com.lottery.admin.order.mapper.OrderMapper;
import com.lottery.admin.order.repository.OrderRepository;
import com.lottery.admin.order.service.OrderOperationService;
import com.lottery.admin.order.statemachine.OrderOperation;
import com.lottery.admin.security.context.UserContext;
import com.lottery.admin.storage.StorageService;
import com.lottery.admin.store.permission.StorePermissionService;
import com.lottery.admin.voucher.dto.VoucherResponse;
import com.lottery.admin.voucher.entity.OrderVoucherEntity;
import com.lottery.admin.voucher.image.*;
import com.lottery.admin.voucher.repository.OrderVoucherRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@Service
public class VoucherService {
    private final StorePermissionService permissions; private final OrderRepository orders; private final OrderVoucherRepository vouchers; private final UserContext users; private final OrderOperationService operations; private final StorageService storage; private final ImageProcessor processor=new ImageProcessor(); private final VoucherWatermarkService watermark=new VoucherWatermarkService();
    public VoucherService(StorePermissionService permissions, OrderRepository orders, OrderVoucherRepository vouchers, UserContext users, OrderOperationService operations, StorageService storage){this.permissions=permissions;this.orders=orders;this.vouchers=vouchers;this.users=users;this.operations=operations;this.storage=storage;}
    @Transactional
    public VoucherResponse upload(UUID orderId, MultipartFile file, String description){
        UUID storeId=permissions.requireCurrentActiveStaffStore().getId(); OrderEntity order=orders.findByIdAndStoreId(orderId,storeId).orElseThrow(()->new BusinessException(ErrorCode.ORDER_NOT_FOUND,"订单不存在"));
        if(order.getOrderStatus()!=com.lottery.admin.order.entity.OrderStatus.PROCESSING) throw new BusinessException(ErrorCode.ORDER_STATUS_CONFLICT,"当前订单状态不允许上传模拟凭证");
        if(vouchers.findByOrderId(orderId).isPresent()) throw new BusinessException(ErrorCode.ORDER_STATUS_CONFLICT,"订单已有模拟凭证");
        byte[] input=ImageValidator.readAndValidate(file); String inputType=file.getContentType(); ProcessedImage safe=processor.process(input,inputType); Instant uploadedAt=Instant.now(); ProcessedImage demo=watermark.watermark(safe,order.getOrderNo(),uploadedAt); UUID batch=UUID.randomUUID(); String base="orders/"+orderId+"/voucher/"+batch+"/"; String originalKey=base+"original."+("image/png".equals(safe.contentType())?"png":"jpg"); String demoKey=base+"demo."+("image/png".equals(demo.contentType())?"png":"jpg"); boolean originalStored=false, demoStored=false;
        try {
            storage.putObject(originalKey,new ByteArrayInputStream(safe.bytes()),safe.bytes().length,safe.contentType()); originalStored=true;
            storage.putObject(demoKey,new ByteArrayInputStream(demo.bytes()),demo.bytes().length,demo.contentType()); demoStored=true;
            OrderVoucherEntity voucher=new OrderVoucherEntity(); voucher.setOrderId(orderId); voucher.setOriginalObjectKey(originalKey); voucher.setWatermarkedObjectKey(demoKey); voucher.setOriginalFileName(safeFileName(file.getOriginalFilename())); voucher.setContentType(safe.contentType()); voucher.setFileSize((long)safe.bytes().length); voucher.setImageWidth(safe.width()); voucher.setImageHeight(safe.height()); voucher.setSha256(safe.sha256()); voucher.setUploadedBy(users.requireUserId()); voucher.setUploadedAt(uploadedAt); voucher.setDescription(description==null?null:description.trim()); vouchers.saveAndFlush(voucher);
            operations.transition(order,OrderOperation.STAFF_UPLOAD_VOUCHER,Map.of("voucherId",voucher.getId().toString(),"fileSize",safe.bytes().length,"contentType",safe.contentType())); orders.saveAndFlush(order); return response(voucher, staffContentUrl(orderId));
        } catch (ObjectOptimisticLockingFailureException e){cleanup(originalStored,originalKey,demoStored,demoKey); throw OrderOperationService.optimisticLock();}
        catch (RuntimeException e){cleanup(originalStored,originalKey,demoStored,demoKey); if(e instanceof BusinessException b && b.getCode()!=ErrorCode.STORAGE_UPLOAD_FAILED && b.getCode()!=ErrorCode.STORAGE_DELETE_FAILED) throw b; throw new BusinessException(ErrorCode.VOUCHER_UPLOAD_FAILED,"模拟凭证上传失败");}
    }
    private void cleanup(boolean original,String originalKey,boolean demo,String demoKey){if(demo)try{storage.deleteObject(demoKey);}catch(RuntimeException ignored){} if(original)try{storage.deleteObject(originalKey);}catch(RuntimeException ignored){}}
    private String safeFileName(String name){if(name==null||name.isBlank())return "voucher"; String n=name.replace('\\','/'); n=Paths.get(n).getFileName().toString().replaceAll("[\\p{Cntrl}]","_"); return n.length()>255?n.substring(n.length()-255):n;}
    @Transactional(readOnly=true) public VoucherResponse getForUser(UUID orderId){OrderEntity o=orders.findByIdAndUserId(orderId,users.requireUserId()).orElseThrow(()->new BusinessException(ErrorCode.ORDER_NOT_FOUND,"订单不存在")); return get(o, userContentUrl(orderId));}
    @Transactional(readOnly=true) public VoucherResponse getForStaff(UUID orderId){UUID store=permissions.requireCurrentStaffStoreId(); OrderEntity o=orders.findByIdAndStoreId(orderId,store).orElseThrow(()->new BusinessException(ErrorCode.ORDER_NOT_FOUND,"订单不存在")); return get(o, staffContentUrl(orderId));}
    @Transactional(readOnly=true) public VoucherContent userContent(UUID orderId){OrderEntity o=orders.findByIdAndUserId(orderId,users.requireUserId()).orElseThrow(()->new BusinessException(ErrorCode.ORDER_NOT_FOUND,"订单不存在")); return content(o);}
    @Transactional(readOnly=true) public VoucherContent staffContent(UUID orderId){UUID store=permissions.requireCurrentStaffStoreId(); OrderEntity o=orders.findByIdAndStoreId(orderId,store).orElseThrow(()->new BusinessException(ErrorCode.ORDER_NOT_FOUND,"订单不存在")); return content(o);}
    private VoucherResponse get(OrderEntity order, String contentUrl){OrderVoucherEntity v=vouchers.findByOrderId(order.getId()).orElseThrow(()->new BusinessException(ErrorCode.VOUCHER_NOT_FOUND,"模拟凭证不存在",org.springframework.http.HttpStatus.NOT_FOUND)); return response(v, contentUrl);}
    private VoucherContent content(OrderEntity order){OrderVoucherEntity v=vouchers.findByOrderId(order.getId()).orElseThrow(()->new BusinessException(ErrorCode.VOUCHER_NOT_FOUND,"模拟凭证不存在",org.springframework.http.HttpStatus.NOT_FOUND)); return new VoucherContent(storage.getObject(v.getWatermarkedObjectKey()), safeContentType(v.getContentType()));}
    @Transactional public OrderDetailResponse waitOffline(UUID orderId){OrderEntity order=staffOrder(orderId); operations.transition(order,OrderOperation.STAFF_WAIT_OFFLINE_CONFIRMATION,Map.of()); return OrderMapper.detail(orders.save(order));}
    @Transactional public OrderDetailResponse complete(UUID orderId){OrderEntity order=staffOrder(orderId); if(vouchers.findByOrderId(orderId).isEmpty()) throw new BusinessException(ErrorCode.VOUCHER_NOT_FOUND,"模拟凭证不存在",org.springframework.http.HttpStatus.NOT_FOUND); operations.transition(order,OrderOperation.STAFF_COMPLETE,Map.of()); return OrderMapper.detail(orders.save(order));}
    private OrderEntity staffOrder(UUID id){UUID store=permissions.requireCurrentActiveStaffStore().getId(); return orders.findByIdAndStoreId(id,store).orElseThrow(()->new BusinessException(ErrorCode.ORDER_NOT_FOUND,"订单不存在"));}
    private VoucherResponse response(OrderVoucherEntity v, String contentUrl){return new VoucherResponse(v.getId(),v.getOrderId(),v.getOriginalFileName(),safeContentType(v.getContentType()),v.getFileSize(),v.getImageWidth(),v.getImageHeight(),v.getUploadedAt(),v.getDescription(),contentUrl);}
    private String userContentUrl(UUID orderId){return "/api/v1/orders/"+orderId+"/voucher/content";}
    private String staffContentUrl(UUID orderId){return "/api/v1/staff/orders/"+orderId+"/voucher/content";}
    private String safeContentType(String contentType){if("image/jpeg".equals(contentType)||"image/png".equals(contentType))return contentType; throw new BusinessException(ErrorCode.VOUCHER_NOT_FOUND,"模拟凭证格式不支持",org.springframework.http.HttpStatus.NOT_FOUND);}
    public record VoucherContent(InputStream stream, String contentType) {}
}
