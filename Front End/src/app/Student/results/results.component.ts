import { Component, OnInit } from '@angular/core';
import { StudentServiceService } from '../../services/student-service.service';
import { CommonModule, NgFor, NgIf } from '@angular/common';
import { RouterModule } from '@angular/router';   // ✅ routerLink support

@Component({
  selector: 'app-results',
  standalone: true,
  templateUrl: './results.component.html',
  styleUrls: ['./results.component.css'],
  imports: [
    CommonModule,
    NgFor,
    NgIf,
    RouterModule   // ✅ REQUIRED for routerLink
  ]
})
export class ResultsComponent implements OnInit {

  results: any[] = [];
  loading: boolean = true;

  constructor(private service: StudentServiceService) {}

  ngOnInit(): void {

    // ✅ SAME USER ID SOURCE AS EXAM SUBMIT
    const userId = Number(localStorage.getItem('userid'));

    if (!userId) {
      console.error('UserId not found in localStorage');
      this.loading = false;
      return;
    }

    this.service.getResults(userId).subscribe({
      next: (data: any[]) => {
        console.log('RESULT DATA 👉', data);
        this.results = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Error fetching results', err);
        this.loading = false;
      }
    });
  }
}
