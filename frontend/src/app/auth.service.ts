import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom, Observable } from 'rxjs';
import { API_BASE_URL } from './api.config';

export interface LoginRequest {
  user_id: string;
  password: string;
}

export interface LoginResponse {
  user_id: string;
  name: string;
  access_token: string;
  token_type: string;
  expires_in: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly loginEndpoint = `${API_BASE_URL}/auth/login`;

  constructor(private readonly http: HttpClient) {}

  async login(request: LoginRequest): Promise<LoginResponse> {
    return firstValueFrom(this.http.post<LoginResponse>(this.loginEndpoint, request, {
      headers: {
        'Content-Type': 'application/json'
      }
    }));
  }
}
