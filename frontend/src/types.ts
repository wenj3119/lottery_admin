export type UserRole = 'USER' | 'STORE_STAFF' | 'PLATFORM_ADMIN';
export type UserStatus = 'ACTIVE' | 'FROZEN' | 'DISABLED';
export interface User { id: string; username: string; phone?: string; nickname?: string; avatarUrl?: string | null; role: UserRole; status: UserStatus; }
export interface AuthTokenResponse { accessToken: string; refreshToken: string; tokenType: string; accessTokenExpiresIn: number; user: User; }
export interface ApiEnvelope<T> { code: string; message: string; data: T; requestId: string; timestamp: string; }
export type StoreStatus = 'ENABLED' | 'DISABLED';
export interface Store { id: string; name: string; code: string; description?: string; addressText?: string; contactName?: string; contactPhone?: string; status: StoreStatus; createdAt: string; updatedAt: string; }
export interface StoreDetail extends Store { staffCount: number; activeStaffCount: number; }
export interface PageResponse<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; }
export interface StoreStaff { id: string; userId: string; username: string; nickname?: string; phone?: string; status: 'ACTIVE' | 'DISABLED'; boundAt: string; boundStoreId: string; boundStoreName: string; }
export interface StaffUser { id: string; username: string; nickname?: string; phone?: string; role: UserRole; status: UserStatus; boundStoreId?: string; boundStoreCode?: string; boundStoreName?: string; createdAt?: string; }
export type GameStatus = 'ENABLED' | 'DISABLED';
export type GameRuleType = 'NUMBER_GROUP';
export interface NumberGroupRule { code: string; name: string; min: number; max: number; selectCount: number; allowDuplicate: boolean; }
export interface GameRuleConfig { groups: NumberGroupRule[]; maxMultiple: number; }
export interface CreateGameRequest { name: string; code: string; description?: string; ruleType: GameRuleType; ruleConfig: GameRuleConfig; unitPrice: number; }
export interface UpdateGameRequest { name: string; description?: string; ruleType: GameRuleType; ruleConfig: GameRuleConfig; unitPrice: number; }
export interface Game { id: string; name: string; code: string; description?: string; ruleType: GameRuleType; ruleConfig: GameRuleConfig; unitPrice: number; status: GameStatus; createdAt: string; updatedAt: string; }
export interface GameDetail extends Game { storeCount: number; enabledStoreCount: number; }
export interface StoreGame { relationId: string; storeId: string; gameId: string; gameCode: string; gameName: string; description?: string; ruleType: GameRuleType; ruleConfig: GameRuleConfig; gameStatus: GameStatus; storeGameStatus: 'ENABLED' | 'DISABLED'; unitPrice: number; boundAt: string; }
export interface SelectionGroup { code: string; numbers: number[]; }
export interface SelectionSet { id: string; groups: SelectionGroup[]; }
export interface SelectionDraft { sets: SelectionSet[]; multiple: number; }
export interface SelectionPreviewResponse { valid: boolean; selection: { sets: SelectionSet[] }; quantity: number; multiple: number; unitPrice: number; totalAmount: number; }
export type OrderStatus = 'CREATED' | 'ACCEPTED' | 'REJECTED' | 'MOCK_PAYMENT_PENDING' | 'MOCK_PAYMENT_SUBMITTED' | 'MOCK_PAYMENT_CONFIRMED' | 'PROCESSING' | 'VOUCHER_UPLOADED' | 'OFFLINE_CONFIRMATION_PENDING' | 'COMPLETED' | 'CANCELLED';
export type PaymentStatus = 'NOT_REQUIRED' | 'MOCK_PAYMENT_PENDING' | 'MOCK_PAYMENT_SUBMITTED' | 'MOCK_PAYMENT_CONFIRMED';
export interface OrderDraft { storeId: string; gameId: string; storeName?: string; gameName: string; ruleConfig: GameRuleConfig; selection: SelectionDraft; preview: SelectionPreviewResponse; idempotencyKey: string; }
export interface OrderListItem { id: string; orderNo: string; userId: string; storeName: string; gameName: string; quantity: number; multiple: number; totalAmount: number; orderStatus: OrderStatus; paymentStatus: PaymentStatus; createdAt: string; updatedAt: string; }
export interface OrderDetail { id: string; orderNo: string; userId: string; storeId: string; storeNameSnapshot: string; gameId: string; gameNameSnapshot: string; gameRuleSnapshot: GameRuleConfig; selectionSnapshot: { sets: SelectionSet[] }; quantity: number; multiple: number; unitPrice: number; totalAmount: number; orderStatus: OrderStatus; paymentStatus: PaymentStatus; cancelReason?: string; cancelledAt?: string; acceptedBy?: string; acceptedAt?: string; rejectReason?: string; rejectedAt?: string; mockPaymentPendingAt?: string; mockPaymentSubmittedAt?: string; mockPaymentConfirmedAt?: string; mockPaymentConfirmedBy?: string; processingStartedAt?: string; processingStartedBy?: string; createdAt: string; updatedAt: string; }
export type OrderOperation = 'USER_CANCEL' | 'STAFF_ACCEPT' | 'STAFF_REJECT' | 'ENTER_MOCK_PAYMENT_PENDING' | 'USER_SUBMIT_MOCK_PAYMENT' | 'STAFF_CONFIRM_MOCK_PAYMENT' | 'STAFF_START_PROCESSING' | 'STAFF_UPLOAD_VOUCHER' | 'STAFF_WAIT_OFFLINE_CONFIRMATION' | 'STAFF_COMPLETE';
export interface OrderTimelineItem { operationType: OrderOperation; beforeStatus: OrderStatus; afterStatus: OrderStatus; createdAt: string; }
export interface OrderOperationLog extends OrderTimelineItem { id: string; orderId: string; operatorId: string; operatorRole: UserRole; operationData?: Record<string, unknown>; }
export interface StaffStore { id: string; name: string; code: string; status: StoreStatus; }
export interface StaffOrderStats { pendingAction: number; statuses: Partial<Record<OrderStatus, number>>; }
export interface CreateOrderResponse { id: string; orderNo: string; storeId: string; storeName: string; gameId: string; gameName: string; selection: { sets: SelectionSet[] }; quantity: number; multiple: number; unitPrice: number; totalAmount: number; orderStatus: OrderStatus; paymentStatus: PaymentStatus; cancelReason?: string; cancelledAt?: string; createdAt: string; updatedAt: string; }
export interface OrderVoucher { id: string; orderId: string; fileName?: string; contentType: string; fileSize: number; imageWidth: number; imageHeight: number; uploadedAt: string; description?: string; contentUrl: string; }
