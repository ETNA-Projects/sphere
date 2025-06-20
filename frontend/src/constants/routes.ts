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
    STUDENTS_BY_ESTABLISHMENT: (establishmentId: number) =>
      `/user/establishment/${establishmentId}/students`,
    USERS_BY_CLASSROOM: (classroomId: number) =>
      `/user/classroom/${classroomId}/users`,
  },
  ADDRESS: {
    BASE: "/address",
    BY_USER: (userId: number | string) => `/user/${userId}/addresses`,
    DETAIL: (id: number | string) => `/address/${id}`,
  },
  CLASSROOM: {
    BASE: "/classroom",
    DETAIL: (id: number | string) => `/classroom/${id}`,
    BY_ESTABLISHMENT: (establishmentId: number) =>
      `/classroom/establishment/${establishmentId}`,
    BY_TEACHER: (teacherId: number) => `/classroom/teacher/${teacherId}`,
    SEARCH: "/classroom/search",
    MY_CLASSROOMS: "/classroom/my-classrooms",
  },
  ESTABLISHMENT: {
    BASE: "/establishment",
    DETAIL: (id: number | string) => `/establishment/${id}`,
  },
  COURSE: {
    BASE: "/course",
    DETAIL: (id: number | string) => `/course/${id}`,
  },
  CHAPTER: {
    BASE: "/chapter",
    DETAIL: (id: number | string) => `/chapter/${id}`,
  },
  DOCUMENT: {
    BASE: "/document",
    DETAIL: (id: number | string) => `/document/${id}`,
  },
  EXERCISE: {
    BASE: "/exercise",
    DETAIL: (id: number | string) => `/exercise/${id}`,
  },
  QUIZ: {
    BASE: "/quiz",
    DETAIL: (id: number | string) => `/quiz/${id}`,
  },
  RESUME: {
    BASE: "/resume",
    DETAIL: (id: number | string) => `/resume/${id}`,
  },
};

export const WEB_ROUTES = {
  HOME: "/",
  LOGIN: "/login",
  REGISTER: "/register",
  PROFILE: "/profile",
  USERS: "/users",
  USER_CREATE: "/users/create",
  USER_DETAIL: (id: number | string) => `/users/${id}`,
  ESTABLISHMENTS: {
    CREATE: "/establishments/create",
    DETAIL: (id: number | string) => `/establishments/${id}`,
  },
  CLASSROOMS: {
    CREATE: "/classrooms/create",
    DETAIL: (id: number | string) => `/classrooms/${id}`,
  },
  COURSES: {
    CREATE: "/courses/create",
    DETAIL: (id: number | string) => `/courses/${id}`,
  },
  QUIZ: "/quiz",
  RESUME: "/resume",
  EXERCISE: "/exercises",
};
