import { Component } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthServiceService } from '../../services/auth-service.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  loginData = {
    email: '',
    password: ''
  };

  isSubmitting = false;

  constructor(
    private authService: AuthServiceService,
    private router: Router
  ) {}

  onSubmit(form: NgForm) {
    if (form.invalid || this.isSubmitting) {
      return;
    }

    this.isSubmitting = true;

    this.authService.loginUser(this.loginData).subscribe({
      next: (res) => {
        if (res?.status === 'SUCCESS' && typeof res.res === 'object' && res.res !== null) {
          const user = res.res;
          localStorage.setItem('userid', String(user.id));
          localStorage.setItem('role', user.role);
          localStorage.setItem('user', JSON.stringify(user));

          if (user.role === 'ADMIN') {
            this.router.navigate(['/admin/exams']);
            return;
          }
          this.router.navigate(['/exams']);
          return;
        }

        const message = typeof res?.res === 'string' ? res.res : 'Invalid email or password';
        alert(message);
        this.isSubmitting = false;
      },
      error: (err) => {
        this.isSubmitting = false;
        const message = err?.error?.res || 'Login failed. Please try again.';
        alert(message);
      }
    });
  }
}
