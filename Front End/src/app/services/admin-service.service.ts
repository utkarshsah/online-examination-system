import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

export interface ExamPayload {
  title: string;
  description: string;
  duration: number;
}

export interface ApiResponse<T> {
  status: string;
  res: T;
}

@Injectable({
  providedIn: 'root'
})
export class AdminServiceService {



  constructor(private http: HttpClient) { }
  private baseUrl: string = environment.apiUrl;


  listAdminExams(id: number) {
    return this.http.get(`${this.baseUrl}/admin/exams/${id}`);
  }

  createExam(userId: number, exam: ExamPayload): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/admin/create-exam/${userId}`, exam);
  }

  getResults(examId: number) {
    return this.http.get(`${this.baseUrl}/admin/results/${examId}`);
  }
  listQuations(id: number) {
    return this.http.get(`${this.baseUrl}/student/exam/${id}`);
  }

  addQuestion(examId: number, questionData: any) {
    return this.http.post(`${this.baseUrl}/admin/add-question/${examId}`, questionData);
  }
  updateQuestion(questionId: number, question: any) {
    return this.http.put(`${this.baseUrl}/admin/update-question/${questionId}`, question)
  }
  deleteQuation(questionId: number) {
    return this.http.delete(`${this.baseUrl}/admin/delete-question/${questionId}`)
  }
  getExamDetails(examId: number) {
    return this.http.get<any>(`${this.baseUrl}/admin/get-exam/${examId}`)
  }

  updateExam(examId: number, exam: any) {
    return this.http.put<any>(`${this.baseUrl}/admin/update-exam/${examId}`, exam)
  }

  getQuestionById(questionId: number) {
    return this.http.get<any>(`${this.baseUrl}/admin/get-question/${questionId}`)
  }

  generateQuestionsWithAI(message: string, numQuestions: number, file?: File | null): Observable<any> {
    const formData = new FormData();
    formData.append('message', message);
    formData.append('numQuestions', numQuestions.toString());
    
    if (file) {
      formData.append('file', file);
    }

    return this.http.post<any>(environment.quizzerapiUrl, formData);
  }
}
