import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatePipe, SlicePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Blog } from '../../services/blog';
import { BlogPost } from '../../models/models';
import { errorMessage } from '../../services/error-message';

@Component({
  selector: 'app-blog-list',
  imports: [FormsModule, RouterLink, DatePipe, SlicePipe],
  templateUrl: './blog-list.html',
  styleUrl: './blog-list.css'
})
export class BlogList implements OnInit {
  private blogService = inject(Blog);

  blogs: BlogPost[] = [];
  category = '';
  date = '';          // yyyy-MM-dd from <input type="date">
  loading = false;
  errorMessage = '';

  ngOnInit(): void {
    this.loadBlogs();
  }

  loadBlogs(): void {
    this.loading = true;
    this.errorMessage = '';
    this.blogService.getAllBlogs(this.category.trim(), this.date).subscribe({
      next: (data) => {
        this.blogs = data;
        this.loading = false;
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.errorMessage = errorMessage(err, 'Could not load blogs');
      }
    });
  }

  clearFilters(): void {
    this.category = '';
    this.date = '';
    this.loadBlogs();
  }
}
