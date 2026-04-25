import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login-page.component.html',
  styleUrls: ['./login-page.component.css']
})
export class LoginPageComponent {
  constructor(private readonly fb: FormBuilder, private readonly authService: AuthService) {
    this.loginForm = this.fb.group({
      userId: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  loginForm!: FormGroup;
  isSubmitting = false;
  loginError = '';

  get userIdControl() {
    return this.loginForm.get('userId');
  }

  get passwordControl() {
    return this.loginForm.get('password');
  }

  submit(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    this.loginError = '';

    const loginRequest = {
      user_id: this.userIdControl?.value as string,
      password: this.passwordControl?.value as string
    };

    this.authService.login(loginRequest).then((response) => {
      console.log('Login success', response);
      this.isSubmitting = false;
    }).catch((error) => {
      console.error('Login failed', error);
      this.loginError = 'Unable to sign in. Please check your credentials and try again.';
      this.isSubmitting = false;
    });
  }
}
