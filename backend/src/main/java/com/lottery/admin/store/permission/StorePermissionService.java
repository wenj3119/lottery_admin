package com.lottery.admin.store.permission;
import com.lottery.admin.common.exception.*; import com.lottery.admin.security.context.*; import com.lottery.admin.store.entity.*; import com.lottery.admin.store.repository.*; import com.lottery.admin.store.service.StoreStaffService; import com.lottery.admin.user.entity.UserRole; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import java.util.*;
@Service public class StorePermissionService { private final UserContext context; private final StoreStaffRepository relations; private final StoreRepository stores; private final StoreStaffService staff;
 public StorePermissionService(UserContext c,StoreStaffRepository r,StoreRepository s,StoreStaffService st){context=c;relations=r;stores=s;staff=st;}
 public UUID requireCurrentStaffStoreId(){if(context.requireRole()!=UserRole.STORE_STAFF)throw new BusinessException(ErrorCode.STORE_STAFF_NOT_BOUND,"当前用户没有所属门店",HttpStatus.FORBIDDEN);return staff.currentStoreId(context.requireUserId());}
 public StoreEntity requireCurrentStaffStore(){return stores.findById(requireCurrentStaffStoreId()).orElseThrow(()->new BusinessException(ErrorCode.STORE_NOT_FOUND,"门店不存在",HttpStatus.NOT_FOUND));}
 public StoreEntity requireCurrentActiveStaffStore(){StoreEntity store=requireCurrentStaffStore();if(store.getStatus()!=StoreStatus.ENABLED)throw new BusinessException(ErrorCode.STORE_DISABLED,"门店已停用",HttpStatus.FORBIDDEN);return store;}
 public void requireStaffAccess(UUID storeId){if(context.requireRole()==UserRole.PLATFORM_ADMIN)return;if(context.requireRole()!=UserRole.STORE_STAFF||!relations.findByUserIdAndStatus(context.requireUserId(),StoreStaffStatus.ACTIVE).map(x->x.getStoreId().equals(storeId)).orElse(false))throw new BusinessException(ErrorCode.STORE_ACCESS_DENIED,"无权访问该门店",HttpStatus.FORBIDDEN);}
 public boolean canAccessStore(UUID id){try{requireStaffAccess(id);return true;}catch(BusinessException e){return false;}}
}
