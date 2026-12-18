import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Comment, LikeSummary } from '../models/models';
import { GATEWAY_URL } from './api.config';

/** Likes and comments. Notification methods can be connected later (UI pending). */
@Injectable({ providedIn: 'root' })
export class Engagement {
  private http = inject(HttpClient);
  private apiUrl = GATEWAY_URL;

  // ----- Likes -----

  getLikeSummary(postId: number, userId?: number | null): Observable<LikeSummary> {
    let params = new HttpParams();
    if (userId) params = params.set('userId', userId);
    return this.http.get<LikeSummary>(`${this.apiUrl}/likes/post/${postId}`, { params });
  }

  addLike(userId: number, postId: number): Observable<unknown> {
    return this.http.post(`${this.apiUrl}/likes`, { userId, postId });
  }

  removeLike(userId: number, postId: number): Observable<unknown> {
    const params = new HttpParams().set('userId', userId).set('postId', postId);
    return this.http.delete(`${this.apiUrl}/likes`, { params });
  }

  // ----- Comments -----

  getComments(postId: number): Observable<Comment[]> {
    return this.http.get<Comment[]>(`${this.apiUrl}/comments/post/${postId}`);
  }

  addComment(content: string, authorId: number, authorName: string, postId: number): Observable<Comment> {
    return this.http.post<Comment>(`${this.apiUrl}/comments`, { content, authorId, authorName, postId });
  }

  editComment(commentId: number, authorId: number, content: string): Observable<Comment> {
    const params = new HttpParams().set('authorId', authorId).set('content', content);
    return this.http.put<Comment>(`${this.apiUrl}/comments/${commentId}`, null, { params });
  }

  deleteComment(commentId: number, authorId: number): Observable<unknown> {
    const params = new HttpParams().set('authorId', authorId);
    return this.http.delete(`${this.apiUrl}/comments/${commentId}`, { params });
  }
}
