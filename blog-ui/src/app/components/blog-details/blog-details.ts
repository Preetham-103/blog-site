import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Blog } from '../../services/blog';
import { Engagement } from '../../services/engagement';
import { Auth } from '../../services/auth';
import { BlogPost, Comment } from '../../models/models';
import { errorMessage } from '../../services/error-message';

@Component({
  selector: 'app-blog-details',
  imports: [FormsModule, RouterLink, DatePipe],
  templateUrl: './blog-details.html',
  styleUrl: './blog-details.css'
})
export class BlogDetails implements OnInit {
  private route = inject(ActivatedRoute);
  private blogService = inject(Blog);
  private engagement = inject(Engagement);
  protected auth = inject(Auth);

  postId = 0;
  blog: BlogPost | null = null;
  comments: Comment[] = [];
  likeCount = 0;
  likedByUser = false;

  newComment = '';
  editingCommentId: number | null = null;
  editContent = '';

  errorMessage = '';
  loading = true;

  ngOnInit(): void {
    // Read the post ID from the route parameter (/blogs/:id).
    this.postId = Number(this.route.snapshot.paramMap.get('id'));

    this.blogService.getBlogById(this.postId).subscribe({
      next: (data) => {
        this.blog = data;
        this.loading = false;
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.errorMessage = errorMessage(err, 'Blog not found');
      }
    });
    this.loadLikes();
    this.loadComments();
  }

  get userId(): number | null {
    return this.auth.getUserId();
  }

  // ----- Likes -----

  loadLikes(): void {
    this.engagement.getLikeSummary(this.postId, this.userId).subscribe({
      next: (summary) => {
        this.likeCount = summary.likeCount;
        this.likedByUser = summary.likedByUser;
      },
      error: (err: HttpErrorResponse) => (this.errorMessage = errorMessage(err))
    });
  }

  toggleLike(): void {
    const userId = this.userId;
    if (!userId) return;

    const request = this.likedByUser
      ? this.engagement.removeLike(userId, this.postId)
      : this.engagement.addLike(userId, this.postId);

    request.subscribe({
      next: () => this.loadLikes(),
      error: (err: HttpErrorResponse) => (this.errorMessage = errorMessage(err))
    });
  }

  // ----- Comments -----

  loadComments(): void {
    this.engagement.getComments(this.postId).subscribe({
      next: (data) => (this.comments = data),
      error: (err: HttpErrorResponse) => (this.errorMessage = errorMessage(err))
    });
  }

  addComment(): void {
    const user = this.auth.getUser();
    if (!user || !this.newComment.trim()) return;

    this.engagement.addComment(this.newComment.trim(), user.userId, user.username, this.postId).subscribe({
      next: () => {
        this.newComment = '';
        this.loadComments();
      },
      error: (err: HttpErrorResponse) => (this.errorMessage = errorMessage(err))
    });
  }

  startEdit(comment: Comment): void {
    this.editingCommentId = comment.commentId;
    this.editContent = comment.content;
  }

  cancelEdit(): void {
    this.editingCommentId = null;
    this.editContent = '';
  }

  saveEdit(comment: Comment): void {
    const userId = this.userId;
    if (!userId || !this.editContent.trim()) return;

    this.engagement.editComment(comment.commentId, userId, this.editContent.trim()).subscribe({
      next: () => {
        this.cancelEdit();
        this.loadComments();
      },
      error: (err: HttpErrorResponse) => (this.errorMessage = errorMessage(err))
    });
  }

  deleteComment(comment: Comment): void {
    const userId = this.userId;
    if (!userId || !confirm('Delete this comment?')) return;

    this.engagement.deleteComment(comment.commentId, userId).subscribe({
      next: () => this.loadComments(),
      error: (err: HttpErrorResponse) => (this.errorMessage = errorMessage(err))
    });
  }
}
