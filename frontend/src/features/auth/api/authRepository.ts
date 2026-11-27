import { apiRequest, setAccessToken } from '../../../shared/api/http';

interface LoginResponse {
  accessToken: string;
  tokenType: string;
}

interface RegisterRequest {
  email: string;
  password: string;
}

export const authRepository = {
  async login(email: string, password: string) {
    const response = await apiRequest<LoginResponse>('/api/v1/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });

    setAccessToken(response.accessToken);
  },

  async register(request: RegisterRequest) {
    await apiRequest('/api/v1/auth/register', {
      method: 'POST',
      body: JSON.stringify(request),
    });

    await this.login(request.email, request.password);
  },
};
