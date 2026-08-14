package com.lottery.admin.store.service;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.store.entity.StoreEntity;
import com.lottery.admin.store.entity.StoreStaffEntity;
import com.lottery.admin.store.entity.StoreStaffStatus;
import com.lottery.admin.store.entity.StoreStatus;
import com.lottery.admin.store.repository.StoreRepository;
import com.lottery.admin.store.repository.StoreStaffRepository;
import com.lottery.admin.user.entity.UserEntity;
import com.lottery.admin.user.entity.UserRole;
import com.lottery.admin.user.entity.UserStatus;
import com.lottery.admin.user.repository.UserRepository;
import com.lottery.admin.user.service.UserCreationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreStaffServiceTest {
    @Mock StoreStaffRepository relations;
    @Mock StoreRepository stores;
    @Mock UserRepository users;
    @Mock UserCreationService creator;

    private StoreStaffService service;
    private UUID storeId;
    private UUID userId;
    private StoreEntity store;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        service = new StoreStaffService(relations, stores, users, creator);
        storeId = UUID.randomUUID();
        userId = UUID.randomUUID();
        store = new StoreEntity();
        ReflectionTestUtils.setField(store, "id", storeId);
        store.setName("Demo Store");
        store.setCode("DEMO-001");
        store.setStatus(StoreStatus.ENABLED);
        user = new UserEntity();
        ReflectionTestUtils.setField(user, "id", userId);
        user.setUsername("staff01");
        user.setPhone("13800001001");
        user.setRole(UserRole.STORE_STAFF);
        user.setStatus(UserStatus.ACTIVE);
    }

    @Test
    void createsActiveStaffAndBindingInCreateFlow() {
        when(stores.findById(storeId)).thenReturn(Optional.of(store));
        StoreStaffEntity binding = new StoreStaffEntity();
        binding.setStoreId(storeId);
        binding.setUserId(userId);
        binding.setStatus(StoreStaffStatus.ACTIVE);
        when(creator.create("staff01", "13800001001", "Password123!", "Demo Staff", UserRole.STORE_STAFF))
                .thenReturn(user);
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(relations.findByStoreIdAndUserId(storeId, userId)).thenReturn(Optional.empty());
        when(relations.findByUserIdAndStatus(userId, StoreStaffStatus.ACTIVE)).thenReturn(Optional.empty());
        when(relations.save(any(StoreStaffEntity.class))).thenReturn(binding);

        UserEntity created = service.createStaff("staff01", "13800001001", "Password123!", "Demo Staff", storeId);

        assertThat(created).isSameAs(user);
        verify(creator).create("staff01", "13800001001", "Password123!", "Demo Staff", UserRole.STORE_STAFF);
        verify(relations).save(argThat(x -> x.getUserId().equals(userId)
                && x.getStoreId().equals(storeId)
                && x.getStatus() == StoreStaffStatus.ACTIVE));
    }

    @Test
    void rejectsMissingStore() {
        UUID missing = UUID.randomUUID();
        when(stores.findById(missing)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createStaff("staff01", "13800001001", "Password123!", null, missing))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ErrorCode.STORE_NOT_FOUND));
        verifyNoInteractions(creator);
    }

    @Test
    void rejectsDisabledStoreBeforeCreatingUser() {
        when(stores.findById(storeId)).thenReturn(Optional.of(store));
        store.setStatus(StoreStatus.DISABLED);

        assertThatThrownBy(() -> service.createStaff("staff01", "13800001001", "Password123!", null, storeId))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ErrorCode.STORE_DISABLED));
        verifyNoInteractions(creator);
    }

    @Test
    void propagatesBindingFailureFromTransactionalFlow() {
        when(stores.findById(storeId)).thenReturn(Optional.of(store));
        when(creator.create(any(), any(), any(), any(), eq(UserRole.STORE_STAFF))).thenReturn(user);
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(relations.findByStoreIdAndUserId(storeId, userId)).thenReturn(Optional.empty());
        when(relations.findByUserIdAndStatus(userId, StoreStaffStatus.ACTIVE)).thenReturn(Optional.empty());
        when(relations.save(any(StoreStaffEntity.class))).thenThrow(new RuntimeException("binding failure"));

        assertThatThrownBy(() -> service.createStaff("staff01", "13800001001", "Password123!", null, storeId))
                .isInstanceOf(RuntimeException.class);
        verify(creator).create(any(), any(), any(), any(), eq(UserRole.STORE_STAFF));
    }
}
