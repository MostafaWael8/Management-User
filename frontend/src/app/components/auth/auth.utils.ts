const ACCESS_TOKEN_KEY = 'spring_access_token';
const TOKEN_RESPONSE_KEY = 'spring_token_response';
const TOKEN_EXPIRES_KEY = 'spring_token_expires_at';
const TOKEN_OBTAINED_KEY = 'spring_token_obtained_at';
const USER_ROLES_KEY = 'spring_user_roles';

export const clearAuthStorage = () => {
  localStorage.removeItem(ACCESS_TOKEN_KEY);
  localStorage.removeItem(TOKEN_RESPONSE_KEY);
  localStorage.removeItem(TOKEN_EXPIRES_KEY);
  localStorage.removeItem(TOKEN_OBTAINED_KEY);
  localStorage.removeItem(USER_ROLES_KEY);
};

export const getStoredAccessToken = () => localStorage.getItem(ACCESS_TOKEN_KEY) ?? '';

const getStoredTokenExpiry = () => {
  const expiry = localStorage.getItem(TOKEN_EXPIRES_KEY);
  console.log('[AuthUtils] stored expiry from localStorage:', expiry);
  if (!expiry) {
    return null;
  }

  const value = Number(expiry);
  return Number.isFinite(value) && value > 0 ? value : null;
};

const getResponseExpiry = () => {
  const rawResponse = localStorage.getItem(TOKEN_RESPONSE_KEY);
  const obtainedAt = localStorage.getItem(TOKEN_OBTAINED_KEY);

  if (!rawResponse || !obtainedAt) {
    return null;
  }

  try {
    const response = JSON.parse(rawResponse) as { expires_in?: number };
    const obtained = Number(obtainedAt);

    if (!response.expires_in || !Number.isFinite(obtained) || obtained <= 0) {
      return null;
    }

    const expiry = obtained + response.expires_in * 1000;
    console.log('[AuthUtils] computed expiry from token response:', expiry, { obtained, expires_in: response.expires_in });
    return expiry;
  } catch {
    return null;
  }
};

const decodeJwtPayload = (token: string) => {
  if (!token) {
    return null;
  }

  const parts = token.split('.');
  if (parts.length < 2) {
    return null;
  }

  try {
    const payload = parts[1].replace(/-/g, '+').replace(/_/g, '/');
    const normalized = payload + '='.repeat((4 - (payload.length % 4)) % 4);
    const decoded = globalThis.atob(normalized);
    return JSON.parse(decoded) as Record<string, unknown>;
  } catch {
    return null;
  }
};

export const getTokenClaims = () => {
  const token = getStoredAccessToken();
  return decodeJwtPayload(token) ?? {};
};

const getStoredUserRoles = () => {
  const storedRoles = localStorage.getItem(USER_ROLES_KEY);
  if (!storedRoles) {
    return [] as string[];
  }

  try {
    const parsed = JSON.parse(storedRoles) as unknown;
    return Array.isArray(parsed)
      ? parsed.filter((entry): entry is string => typeof entry === 'string')
      : [];
  } catch {
    return [];
  }
};

export const hasAdminRole = () => {
  const claims = getTokenClaims();
  const roleCandidates = [
    getStoredUserRoles(),
    claims["roles"],
    claims["role"],
    claims["authorities"],
    claims["authority"],
    claims["scope"],
    (claims["realm_access"] as { roles?: string[] } | undefined)?.roles,
    (claims["resource_access"] as Record<string, { roles?: string[] }> | undefined)?.['spring-client']?.roles,
  ];

  const flatRoles = roleCandidates
    .flatMap((value) => {
      if (Array.isArray(value)) {
        return value.filter((entry): entry is string => typeof entry === 'string');
      }

      return typeof value === 'string' ? [value] : [];
    })
    .map((role) => role.toLowerCase());

  return flatRoles.some((role) => role.includes('admin') || role === 'administrator' || role === 'role_admin');
};

export const isTokenValid = () => {
  const token = getStoredAccessToken();
  console.log('[AuthUtils] token present:', !!token);
  if (!token) {
    return false;
  }

  const storedExpiry = getStoredTokenExpiry();
  if (storedExpiry !== null && storedExpiry > Date.now()) {
    console.log('[AuthUtils] token valid using stored expiry');
    return true;
  }

  const computedExpiry = getResponseExpiry();
  const valid = computedExpiry !== null && computedExpiry > Date.now();
  console.log('[AuthUtils] token valid using response expiry:', valid, { computedExpiry, now: Date.now() });
  return valid;
};
