export interface CourseDto {
  id: number;
  courseName: string;
  classroomName: string;
  teacherUsername?: string;
}

export interface CreateCourseRequest {
  courseName: string;
  classroomId: number;
  teacherId?: number;
}

export interface UpdateCourseRequest {
  courseName?: string;
  classroomId?: number;
  teacherId?: number;
}
