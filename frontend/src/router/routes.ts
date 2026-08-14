export const routes = {
  stores: '/stores',
  orders: '/orders',
  profile: '/profile',
  game: (storeId: string, gameId: string) => `/stores/${storeId}/games/${gameId}`,
  selection: (storeId: string, gameId: string) => `/stores/${storeId}/games/${gameId}/select`,
};
