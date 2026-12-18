import { Component, OnInit, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Blog } from '../../services/blog';
import { Auth } from '../../services/auth';
import { BlogPost } from '../../models/models';
import { errorMessage } from '../../services/error-message';

@Component({
  selector: 'app-my-blogs',
  imports: [RouterLink, DatePipe],
  templateUrl: './my-blogs.html'
})
export class MyBlogs implements OnInit {
  private blogService = inject(Blog);
  private auth = inject(Auth);
  private router = inject(Router);

  blogs: BlogPost[] = [];
  loading = false;
  errorMessage = '';
  successMessage = '';

  ngOnInit(): void {
    if (!this.auth.isLoggedIn()) {
      this.router.navigate(['/login']);
      return;
    }
    this.loadMyBlogs();
  }

  loadMyBlogs(): void {
    const userId = this.auth.getUserId();
    if (!userId) return;

    this.loading = true;
    this.blogService.getUserBlogs(userId).subscribe({
      next: (data) => {
        this.blogs = data;
        this.loading = false;
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.errorMessage = errorMessage(err, 'Could not load your blogs');
      }
    });
  }

  deleteBlog(blog: BlogPost): void {
    const userId = this.auth.getUserId();
    if (!userId || !confirm(`Delete "${blog.blogName}"? This cannot be undone.`)) return;

    this.errorMessage = '';
    this.successMessage = '';
    this.blogService.deleteBlog(blog.blogId, userId).subscribe({
      next: () => {
        this.successMessage = 'Blog deleted.';
        this.loadMyBlogs();
      },
      error: (err: HttpErrorResponse) => (this.errorMessage = errorMessage(err, 'Could not delete blog'))
    });
  }
}
