export type UserRole = 'REQUESTER' | 'APPROVER';

export interface MockUser {
  username: string;
  role: UserRole;
}

export interface LoginRequest {
  username: string;
}

export interface LoginResponse {
  accessToken: string;
}

export interface AuthenticatedUser extends MockUser {}
