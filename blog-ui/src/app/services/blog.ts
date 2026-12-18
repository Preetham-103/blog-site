import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BlogPost, CreateBlogRequest } from '../models/models';
import { GATEWAY_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class Blog {
  private http = inject(HttpClient);
  private apiUrl = `${GATEWAY_URL}/blogs`;

  /** Search with optional filters; with neither filter it returns all blogs. */
  getAllBlogs(category?: string, date?: string): Observable<BlogPost[]> {
    let params = new HttpParams();

    if (category) params = params.set('category', category);
    if (date) params = params.set('date', date);

    return this.http.get<BlogPost[]>(`${this.apiUrl}/search`, { params });
  }

  getBlogById(blogId: number): Observable<BlogPost> {
    return this.http.get<BlogPost>(`${this.apiUrl}/${blogId}`);
  }

  getUserBlogs(userId: number): Observable<BlogPost[]> {
    return this.http.get<BlogPost[]>(`${this.apiUrl}/user/${userId}`);
  }

  createBlog(blogData: CreateBlogRequest): Observable<BlogPost> {
    return this.http.post<BlogPost>(this.apiUrl, blogData);
  }

  deleteBlog(blogId: number, userId: number): Observable<{ message: string }> {
    return this.http.delete<{ message: string }>(`${this.apiUrl}/${blogId}/user/${userId}`);
  }
}
