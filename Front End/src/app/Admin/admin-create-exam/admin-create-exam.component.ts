import { Component } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { AdminServiceService, ExamPayload } from '../../services/admin-service.service';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-admin-create-exam',
  imports: [FormsModule, RouterLink, NgIf],
  templateUrl: './admin-create-exam.component.html',
  styleUrl: './admin-create-exam.component.css'
})
export class AdminCreateExamComponent {

  exam: ExamPayload = {
    title: '',
    description: '',
    duration: 0
  };

  userId: number = 0;
  response = '';
  isSubmitting = false;

  constructor(
    private examService: AdminServiceService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit() {
    const routeUserId = Number(this.route.snapshot.paramMap.get('userId'));
    const storedUserId = Number(localStorage.getItem('userid'));
    this.userId = Number.isFinite(routeUserId) && routeUserId > 0 ? routeUserId : storedUserId;

    if (!this.userId) {
      this.response = 'Invalid session. Please login again.';
      this.router.navigate(['/login']);
    }
  }

  createExam(form: NgForm) {
    if (form.invalid || this.isSubmitting || !this.userId) {
      return;
    }

    this.isSubmitting = true;
    this.response = '';

    this.examService.createExam(this.userId, this.exam).subscribe({
      next: (res) => {
        if (res?.status !== 'SUCCESS') {
          this.response = typeof res?.res === 'string' ? res.res : 'Failed to create exam.';
          this.isSubmitting = false;
          return;
        }

        this.response = 'Exam created successfully!';
        form.resetForm({
          title: '',
          description: '',
          duration: 0
        });
        this.router.navigate(['/admin/exams']);
      },
      error: (err) => {
        this.response = err?.error?.res || 'Error creating exam. Please try again.';
        this.isSubmitting = false;
      }
    });
  }
}
