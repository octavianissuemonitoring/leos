import { HttpClientTestingModule } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { LeosLegacyService } from './leos-legacy.service';

describe('LeosLegacyService', () => {
  let service: LeosLegacyService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    service = TestBed.inject(LeosLegacyService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
