import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { StudentServiceService } from '../../services/student-service.service';
import { FormsModule } from '@angular/forms';
import { NgFor, NgIf } from '@angular/common';
import { interval, Subscription } from 'rxjs';
import { takeWhile } from 'rxjs/operators';

@Component({
  selector: 'app-exam',
  standalone: true,
  imports: [FormsModule, NgFor, NgIf],
  templateUrl: './exam.component.html',
  styleUrls: ['./exam.component.css']
})
export class ExamComponent implements OnInit, OnDestroy {

  quations: any[] = [];
  examdata: any = null;

  // ✅ FIX 1: userId nullable
  userId: number | null = null;

  selectedAnswers: { [key: number]: string } = {};

  timeLeft = 0;
  timerSubscription: Subscription | null = null;
  timerDisplay = '';

  isSubmitted = false;

  constructor(
    private service: StudentServiceService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {

    // ✅ FIX 2–4: safe userId fetch
    const storedId = localStorage.getItem('userid');
    if (!storedId) {
      alert('User not logged in properly. Please login again.');
      this.router.navigate(['/login']);
      return;
    }
    this.userId = Number(storedId);

    const examId = Number(this.route.snapshot.paramMap.get('id'));

    this.service.listQuations(examId).subscribe({
      next: (data: any[]) => {
        this.quations = data || [];
      }
    });

    this.service.getExamData(examId).subscribe({
      next: (data: any) => {
        this.examdata = data;
        this.timeLeft = (data?.duration || 30) * 60;
        this.startTimer();
      }
    });
  }

  ngOnDestroy(): void {
    this.timerSubscription?.unsubscribe();
  }

  startTimer(): void {
    this.updateTimerDisplay();
    this.timerSubscription = interval(1000)
      .pipe(takeWhile(() => this.timeLeft > 0))
      .subscribe(() => {
        this.timeLeft--;
        this.updateTimerDisplay();
        if (this.timeLeft === 0) this.onTimeUp();
      });
  }

  updateTimerDisplay(): void {
    const m = Math.floor(this.timeLeft / 60);
    const s = this.timeLeft % 60;
    this.timerDisplay = `${m}:${s.toString().padStart(2, '0')}`;
  }

  onTimeUp(): void {
    alert('Time is up! Exam will be submitted automatically.');
    this.onSubmit();
  }

  onOptionSelect(questionId: number, optionLetter: string): void {
    this.selectedAnswers[questionId] = optionLetter;
  }

  getAnsweredCount(): number {
    return Object.keys(this.selectedAnswers || {}).length;
  }

  onSubmit(): void {

    // 🧪 EXTRA SAFETY (recommended)
    if (!this.userId) {
      alert('Invalid user session');
      return;
    }

    if (this.isSubmitted) return;

    if (Object.keys(this.selectedAnswers).length !== this.quations.length) {
      alert('Please answer all questions before submitting.');
      return;
    }

    this.isSubmitted = true;
    this.timerSubscription?.unsubscribe();

    const examId = Number(this.route.snapshot.paramMap.get('id'));

    const payload = {
      userId: this.userId,
      answers: this.selectedAnswers
    };

    console.log('FINAL PAYLOAD 👉', payload);

    this.service.submitExam(examId, payload).subscribe({
      next: () => {
        alert('Exam submitted successfully!');
        this.router.navigate(['/results', this.userId]);
      },
      error: err => {
        console.error('Submit error', err);
        alert('Failed to submit exam');
        this.isSubmitted = false;
      }
    });
  }
}
