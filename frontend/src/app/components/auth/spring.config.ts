const DEFAULT_BACKEND_URL = 'http://localhost:8080';

const readStoredValue = (key: string, fallback: string) => {
  if (typeof window === 'undefined') {
    return fallback;
  }

  return localStorage.getItem(key) ?? fallback;
};

export const getSpringBackendBaseUrl = () => {
  const configured = readStoredValue('spring_backend_url', DEFAULT_BACKEND_URL).replace(/\/$/, '');
  return configured || DEFAULT_BACKEND_URL;
};

export const getAuthLoginUrl = () => {
  const override = readStoredValue('spring_login_url', '');
  if (override) {
    return override;
  }

  return `${getSpringBackendBaseUrl()}/api/auth/login`;
};
