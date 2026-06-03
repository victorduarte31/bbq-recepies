export interface User {
  id: string;
  name: string;
  email: string;
  role: 'admin' | 'pitmaster' | 'user';
}

export interface Credentials {
  email: string;
  password: string;
}

export interface RegisterPayload {
  name: string;
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}
