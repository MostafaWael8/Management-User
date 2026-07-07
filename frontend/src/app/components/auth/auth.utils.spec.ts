import { clearAuthStorage, hasAdminRole } from './auth.utils';

describe('auth utils', () => {
  beforeEach(() => {
    clearAuthStorage();
  });

  it('detects admin role from a JWT payload', () => {
    const token = 'eyJhbGciOiJub25lIn0.eyJyb2xlcyI6WyJST0xFX1VTRVIiLCJBRE1JTiJdfQ.';
    localStorage.setItem('spring_access_token', token);

    expect(hasAdminRole()).toBeTruthy();
  });

  it('returns false when the token has no admin role', () => {
    const token = 'eyJhbGciOiJub25lIn0.eyJyb2xlcyI6WyJST0xFX1VTRVIiXX0.';
    localStorage.setItem('spring_access_token', token);

    expect(hasAdminRole()).toBeFalsy();
  });
});
