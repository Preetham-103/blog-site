import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Auth } from '../../services/auth';
import { errorMessage } from '../../services/error-message';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html'
})
export class Login {
  private auth = inject(Auth);
  private router = inject(Router);

  username = '';
  password = '';
  errorMessage = '';
  loading = false;

  onLogin(): void {
    this.errorMessage = '';
    if (!this.username.trim() || !this.password) {
      this.errorMessage = 'Username and password are required.';
      return;
    }

    this.loading = true;
    this.auth.login({ username: this.username.trim(), password: this.password }).subscribe({
      next: (response) => {
        this.auth.saveUser(response);   // store user identifier for the demo workflow
        this.loading = false;
        this.router.navigate(['/blogs']);
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.errorMessage = errorMessage(err, 'Login failed');
      }
    });
  }
}
