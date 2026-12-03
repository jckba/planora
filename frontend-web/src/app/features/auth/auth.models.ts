export interface LoginRequest {
  identifier: string;
  password: string;
}

export interface LoginUserInfo {
  email: string;
  firstName: string;
  lastName: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  nextStep?: OnboardingNextStep | null;
  user?: LoginUserInfo | null;
}

export interface UserRegistrationRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  confirmPassword: string;
}

export interface UsernameSuggestionsResponse {
  suggestions: string[];
}

export interface CompleteRegistrationRequest {
  username: string;
  primaryCurrencyId: number;
  firstName?: string;
  lastName?: string;
}

export interface EmailVerificationConfirmationResponse {
  message: string;
  token: string;
  tokenType: string;
  expiresIn: number;
}

export type OnboardingNextStep =
  | 'EMAIL_VERIFICATION'
  | 'PROFILE_COMPLETION';

export type GoogleSessionStatus =
  | 'AUTHENTICATED'
  | 'REGISTRATION_REQUIRED'
  | 'LINK_REQUIRED';

export interface GoogleSessionResponse {
  status: GoogleSessionStatus;
  email: string | null;
  firstName: string | null;
  lastName: string | null;
  login: LoginResponse | null;
}

export interface GoogleRegistrationRequest {
  username: string;
  firstName: string;
  lastName: string;
  primaryCurrencyId: number;
}
