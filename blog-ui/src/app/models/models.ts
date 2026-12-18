// Shapes of the JSON returned by the backend services (via the API Gateway).

export interface User {
  userId: number;
  username: string;
  email: string;
}

export interface AuthResponse extends User {
  message: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

/** The "BlogPost" concept from the UML; returned by Blog Service as BlogResponse. */
export interface BlogPost {
  blogId: number;
  blogName: string;
  category: string;
  article: string;
  authorName: string | null;
  userId: number;
  createdAt: string;
}

export interface CreateBlogRequest {
  blogName: string;
  category: string;
  article: string;
  authorName: string;
  userId: number;
}

export interface LikeSummary {
  postId: number;
  likeCount: number;
  likedByUser: boolean;
}

export interface Comment {
  commentId: number;
  content: string;
  authorId: number;
  authorName: string | null;
  postId: number;
  timestamp: string;
}
