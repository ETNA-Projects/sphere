export const API_ROUTES = {
  AUTH: {
    LOGIN: "/authenticate",
    REGISTER: "/register",
    ME: "/me",
    REFRESH: "/auth/refresh",
  },
  USER: {
    BASE: "/user",
    DETAIL: (id: number | string) => `/user/${id}`,
    FULL_DETAIL: (id: number) => `/user/${id}/full`,
  },
  ADDRESS: {
    BASE: "/address",
    BY_USER: (userId: number | string) => `/user/${userId}/addresses`,
    DETAIL: (id: number | string) => `/address/${id}`,
  },
};

export const WEB_ROUTES = {
  HOME: "/",
  LOGIN: "/login",
  REGISTER: "/register",
  PROFILE: "/profile",
  USERS: "/users",
  USER_DETAIL: (id: number | string) => `/users/${id}`,
  QUIZ: "/quiz",
  RESUME: "/resume",
  EXERCISE: "/exercises",
};
