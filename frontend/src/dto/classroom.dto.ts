export interface ClassroomDto {
  id: number;
  className: string;
  establishmentName: string;
  mainTeacherUsername?: string;
  classLevel?: string;
  studentUsernames?: string[];
  courseNames?: string[];
}

export interface CreateClassroomRequest {
  className: string;
  establishmentId: number;
  mainTeacherId?: number;
  classLevel?: string;
  studentIds?: number[];
  courseIds?: number[];
}

export interface UpdateClassroomRequest {
  className?: string;
  establishmentId?: number;
  mainTeacherId?: number;
  classLevel?: string;
  studentIds?: number[];
  courseIds?: number[];
}
