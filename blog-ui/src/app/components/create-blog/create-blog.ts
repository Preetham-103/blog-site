import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Blog } from '../../services/blog';
import { Auth } from '../../services/auth';
import { errorMessage } from '../../services/error-message';

@Component({
  selector: 'app-create-blog',
  imports: [FormsModule],
  templateUrl: './create-blog.html',
  styleUrl: './create-blog.css'
})
export class CreateBlog implements OnInit {
  private blogService = inject(Blog);
  private auth = inject(Auth);
  private router = inject(Router);

  // Same rules as the Blog Service.
  readonly MIN_NAME = 20;
  readonly MIN_CATEGORY = 20;
  readonly MIN_WORDS = 1000;

  blogName = '';
  category = '';
  article = '';

  errorMessage = '';
  loading = false;

  ngOnInit(): void {
    if (!this.auth.isLoggedIn()) {
      this.router.navigate(['/login']);
    }
  }

  get wordCount(): number {
    const text = this.article.trim();
    return text ? text.split(/\s+/).length : 0;
  }

  get nameValid(): boolean { return this.blogName.trim().length >= this.MIN_NAME; }
  get categoryValid(): boolean { return this.category.trim().length >= this.MIN_CATEGORY; }
  get articleValid(): boolean { return this.wordCount >= this.MIN_WORDS; }
  get formValid(): boolean { return this.nameValid && this.categoryValid && this.articleValid; }

  onSubmit(): void {
    this.errorMessage = '';
    const user = this.auth.getUser();
    if (!user) {
      this.router.navigate(['/login']);
      return;
    }
    if (!this.formValid) {
      this.errorMessage = 'Please fix the highlighted fields before publishing.';
      return;
    }

    this.loading = true;
    this.blogService.createBlog({
      blogName: this.blogName.trim(),
      category: this.category.trim(),
      article: this.article.trim(),
      authorName: user.username,
      userId: user.userId
    }).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/blogs']);
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.errorMessage = errorMessage(err, 'Could not create blog');
      }
    });
  }
}
