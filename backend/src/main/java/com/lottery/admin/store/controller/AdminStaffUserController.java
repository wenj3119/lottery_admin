package com.lottery.admin.store.controller;

import com.lottery.admin.common.api.ApiResponse;
import com.lottery.admin.common.api.PageResponse;
import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.common.web.RequestIdFilter;
import com.lottery.admin.store.dto.StaffUserRequest;
import com.lottery.admin.store.dto.StaffUserResponse;
import com.lottery.admin.store.entity.StoreEntity;
import com.lottery.admin.store.entity.StoreStaffEntity;
import com.lottery.admin.store.entity.StoreStaffStatus;
import com.lottery.admin.store.repository.StoreRepository;
import com.lottery.admin.store.repository.StoreStaffRepository;
import com.lottery.admin.store.service.StoreStaffService;
import com.lottery.admin.user.entity.UserEntity;
import com.lottery.admin.user.entity.UserRole;
import com.lottery.admin.user.entity.UserStatus;
import com.lottery.admin.user.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/staff-users")
public class AdminStaffUserController {
    private final StoreStaffService service;
    private final UserRepository users;
    private final StoreStaffRepository relations;
    private final StoreRepository stores;

    public AdminStaffUserController(StoreStaffService service, UserRepository users, StoreStaffRepository relations, StoreRepository stores) {
        this.service = service;
        this.users = users;
        this.relations = relations;
        this.stores = stores;
    }

    @PostMapping
    public ApiResponse<StaffUserResponse> create(@Valid @RequestBody StaffUserRequest request) {
        UserEntity user = service.createStaff(request.username(), request.phone(), request.password(), request.nickname(), request.storeId());
        StoreEntity store = stores.findById(request.storeId()).orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND, "门店不存在"));
        return ok(response(user, store));
    }

    @GetMapping
    public ApiResponse<PageResponse<StaffUserResponse>> list(@RequestParam(required = false) String keyword,
                                                              @RequestParam(required = false) UserStatus status,
                                                              @RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 100 || keyword != null && keyword.trim().length() > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "分页或搜索参数不正确");
        }
        Page<UserEntity> resultPage = users.findAll((root, query, cb) -> {
            var predicate = cb.equal(root.get("role"), UserRole.STORE_STAFF);
            if (status != null) predicate = cb.and(predicate, cb.equal(root.get("status"), status));
            if (keyword != null && !keyword.trim().isEmpty()) {
                String value = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                predicate = cb.and(predicate, cb.or(cb.like(cb.lower(root.get("username")), value), cb.like(cb.lower(root.get("phone")), value), cb.like(cb.lower(root.get("nickname")), value)));
            }
            return predicate;
        }, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));

        var ids = resultPage.getContent().stream().map(UserEntity::getId).toList();
        var bound = relations.findByUserIdInAndStatus(ids, StoreStaffStatus.ACTIVE);
        var byUser = new HashMap<UUID, StoreStaffEntity>();
        bound.forEach(binding -> byUser.put(binding.getUserId(), binding));
        var storeIds = bound.stream().map(StoreStaffEntity::getStoreId).toList();
        var byStore = new HashMap<UUID, StoreEntity>();
        stores.findAllById(storeIds).forEach(store -> byStore.put(store.getId(), store));
        var result = resultPage.getContent().stream().map(user -> {
            StoreStaffEntity binding = byUser.get(user.getId());
            StoreEntity store = binding == null ? null : byStore.get(binding.getStoreId());
            return response(user, store);
        }).toList();
        return ok(new PageResponse<>(result, resultPage.getNumber(), resultPage.getSize(), resultPage.getTotalElements(), resultPage.getTotalPages()));
    }

    private StaffUserResponse response(UserEntity user, StoreEntity store) {
        return new StaffUserResponse(user.getId(), user.getUsername(), user.getNickname(), mask(user.getPhone()), user.getRole(), user.getStatus(),
                store == null ? null : store.getId(), store == null ? null : store.getCode(), store == null ? null : store.getName(), user.getCreatedAt());
    }

    private String mask(String phone) { return phone == null || phone.length() < 7 ? phone : phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4); }
    private <T> ApiResponse<T> ok(T data) { String requestId = org.slf4j.MDC.get(RequestIdFilter.MDC_KEY); return ApiResponse.success(data, requestId == null ? ApiResponse.fallbackRequestId() : requestId); }
}
