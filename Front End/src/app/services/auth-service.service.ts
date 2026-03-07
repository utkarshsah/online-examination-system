import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

export interface AuthUser {
  id: number;
  name: string;
  email: string;
  role: string;
}

export interface ApiResponse<T> {
  status: string;
  res: T;
}

export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterPayload {
  name: string;
  email: string;
  password: string;
  role: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthServiceService {

  // ✅ Base URL from environment
  private baseUrl: string = environment.apiUrl;

  constructor(private http: HttpClient) {}

  addUser(userData: RegisterPayload): Observable<ApiResponse<AuthUser | string>> {
    return this.http.post<ApiResponse<AuthUser | string>>(
      `${this.baseUrl}/auth/register`,
      userData
    );
  }

  loginUser(formData: LoginPayload): Observable<ApiResponse<AuthUser | string>> {
    return this.http.post<ApiResponse<AuthUser | string>>(
      `${this.baseUrl}/auth/login`,
      formData
    );
  }
}
