export interface DocumentDto {
  id: number;
  title: string;
  description?: string;
  fileName: string;
  storageUrl: string;
  chapterName: string;
  creatorUsername: string;
  createdAt: string;
}

export interface CreateDocumentRequest {
  title: string;
  description?: string;
  fileName: string;
  storageUrl: string;
  chapterId: number;
  creatorId?: number;
}

export interface UpdateDocumentRequest {
  title?: string;
  description?: string;
  fileName?: string;
  storageUrl?: string;
  chapterId?: number;
  creatorId?: number;
}
