import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { EuiAppShellService } from '@eui/core';
import { TranslateModule } from '@ngx-translate/core';

import { AdministrationService } from '@/shared/services/administration.service';
import { LeosDialogService } from '@/shared/services/leos-dialog.service';
import { UserInfoComponent } from './user-info.component';

describe('UserInfoComponent', () => {
  let component: UserInfoComponent;
  let fixture: ComponentFixture<UserInfoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UserInfoComponent, HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: AdministrationService, useValue: jasmine.createSpyObj('AdministrationService', ['getUsers', 'getEntities', 'saveUser', 'deleteUser']) },
        { provide: EuiAppShellService, useValue: {} },
        { provide: LeosDialogService, useValue: jasmine.createSpyObj('LeosDialogService', ['openConfirmDialog']) },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(UserInfoComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
