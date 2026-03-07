import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class StudentServiceService {

  private baseUrl: string = 'http://localhost:8081';

  constructor(private http: HttpClient) {}

  // ✅ List all exams
  listExams(): Observable<any> {
    return this.http.get(`${this.baseUrl}/student/exams`);
  }

  // ✅ List questions for a specific exam
  listQuations(examId: number): Observable<any> {
    return this.http.get(`${this.baseUrl}/student/exam/${examId}`);
  }

  // ✅ Get exam basic data
  getExamData(examId: number): Observable<any> {
    return this.http.get(`${this.baseUrl}/student/exam/data/${examId}`);
  }

  // ✅ SUBMIT EXAM (FINAL & CORRECT)
  // 🔴 NOTE: Ab sirf 2 params hain (examId + payload)
  submitExam(examId: number, payload: any): Observable<any> {
    return this.http.post(
      `${this.baseUrl}/student/submit-exam/${examId}`,
      payload
    );
  }

  // ✅ Get results by user id
  getResults(userId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/student/results/${userId}`);
  }
}
