import { Component } from '@angular/core';
import { lastValueFrom } from 'rxjs';
import { FormsModule, NgForm } from '@angular/forms';
import { AdminServiceService, ExamPayload } from '../../services/admin-service.service';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NgIf, NgClass } from '@angular/common';

@Component({
  selector: 'app-admin-create-exam',
  imports: [FormsModule, RouterLink, NgIf, NgClass],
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
  generateWithAI = false;
  numQuestions = 10;
  selectedFile: File | null = null;
  fileError = '';
  readonly MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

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

  onFileSelected(event: any) {
    const file = event.target.files?.[0];
    this.fileError = '';

    if (!file) {
      this.selectedFile = null;
      return;
    }

    // Validate file size
    if (file.size > this.MAX_FILE_SIZE) {
      this.fileError = `File size exceeds 10MB limit. Current size: ${(file.size / (1024 * 1024)).toFixed(2)}MB`;
      this.selectedFile = null;
      return;
    }

    // Validate file type
    if (!file.type.match('application/pdf')) {
      this.fileError = 'Only PDF files are allowed';
      this.selectedFile = null;
      return;
    }

    this.selectedFile = file;
  }

  clearFile() {
    this.selectedFile = null;
    this.fileError = '';
  }

  async createExam(form: NgForm) {
    if (form.invalid || this.isSubmitting || !this.userId) {
      return;
    }

    try {
      this.isSubmitting = true;
      this.response = '';

      let aiQuestions: any[] = [];
      if (this.generateWithAI) {
        // Validate description length
        if (this.exam.description.length < 10) {
          this.response = 'Description must be at least 10 characters for AI generation';
          this.isSubmitting = false;
          return;
        }

        this.response = 'Generating questions with AI. This may take a moment...';
        const aiRes = await lastValueFrom(
          this.examService.generateQuestionsWithAI(
            this.exam.description,
            this.numQuestions,
            this.selectedFile
          )
        );
        if (aiRes && aiRes.questions) {
          aiQuestions = aiRes.questions;
        }
      }

      this.response = 'Creating Exam...';
      const createRes = await lastValueFrom(this.examService.createExam(this.userId, this.exam));

      if (createRes?.status !== 'SUCCESS') {
        this.response = typeof createRes?.res === 'string' ? createRes.res : 'Failed to create exam.';
        this.isSubmitting = false;
        return;
      }

      let examId = typeof createRes.res === 'object' && createRes.res !== null ? createRes.res.id : null;
      if (!examId && typeof createRes.res === 'number') examId = createRes.res;

      if (this.generateWithAI && aiQuestions.length > 0) {
        if (examId) {
          this.response = 'Saving generated questions...';
          for (let q of aiQuestions) {
             const answerMap = ['A', 'B', 'C', 'D'];
             const formatted = {
                content: q.question,
                optionA: q.data.options[0],
                optionB: q.data.options[1],
                optionC: q.data.options[2],
                optionD: q.data.options[3],
                correctAnswer: answerMap[q.data.answer]
             };
             await lastValueFrom(this.examService.addQuestion(examId, formatted));
          }
        } else {
          console.warn('Could not extract examId from response. AI questions were generated but not saved to the exam.');
        }
      }

      this.response = 'Exam created successfully!';
      form.resetForm({
        title: '',
        description: '',
        duration: 0
      });
      this.generateWithAI = false;
      this.numQuestions = 10;
      this.selectedFile = null;
      this.fileError = '';
      this.router.navigate(['/admin/exams']);

    } catch (err: any) {
      this.response = err?.error?.res || err?.message || 'Error creating exam. Please try again.';
    } finally {
      this.isSubmitting = false;
    }
  }
}
