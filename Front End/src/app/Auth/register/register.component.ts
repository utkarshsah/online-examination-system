import { Component } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { AuthServiceService } from '../../services/auth-service.service';
import { Router, RouterLink } from '@angular/router';

import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css'
})
export class RegisterComponent {
  registerData = {
    name: '',
    email: '',
    password: '',
    role: ''
  };

  isSubmitting = false;

  constructor(private service: AuthServiceService, private router: Router) {}

  addUser(form: NgForm) {
    if (form.invalid || this.isSubmitting) {
      return;
    }

    this.isSubmitting = true;

    this.service.addUser(this.registerData).subscribe({
      next: (response: any) => {
        if (response?.status !== 'SUCCESS') {
          const message =
            typeof response?.res === 'string'
              ? response.res
              : 'Unable to create account. Please check details.';
          alert(message);
          this.isSubmitting = false;
          return;
        }

        alert('Account created successfully. Please login.');
        form.resetForm({
          name: '',
          email: '',
          password: '',
          role: ''
        });
        this.router.navigate(['/login']);
      },
      error: (err) => {
        this.isSubmitting = false;
        const message = err?.error?.res || 'Registration failed. Please try again.';
        alert(message);
      }
    });
  }
}
