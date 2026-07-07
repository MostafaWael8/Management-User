import { HttpClientTestingModule } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule],
      providers: [AuthService],
    });

    service = TestBed.inject(AuthService);
    localStorage.clear();
  });

  it('detects admin role from stored roles', () => {
    localStorage.setItem('spring_user_roles', JSON.stringify(['ADMIN']));

    expect(service.hasRole('ADMIN')).toBeTrue();
    expect(service.isAdmin()).toBeTrue();
  });
});
