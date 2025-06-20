export interface ChapterDto {
  id: number;
  chapterName: string;
  courseName: string;
}

export interface CreateChapterRequest {
  chapterName: string;
  courseId: number;
}

export interface UpdateChapterRequest {
  chapterName?: string;
  courseId?: number;
}
