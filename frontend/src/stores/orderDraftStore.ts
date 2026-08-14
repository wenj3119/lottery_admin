import { create } from 'zustand';
import { createJSONStorage, persist } from 'zustand/middleware';
import type { OrderDraft } from '../types';

interface OrderDraftState { draft: OrderDraft | null; setDraft: (draft: OrderDraft) => void; clear: () => void; }
export const useOrderDraftStore = create<OrderDraftState>()(persist((set) => ({ draft: null, setDraft: (draft) => set({ draft }), clear: () => set({ draft: null }) }), { name: 'lottery_admin_order_draft', storage: createJSONStorage(() => sessionStorage) }));
