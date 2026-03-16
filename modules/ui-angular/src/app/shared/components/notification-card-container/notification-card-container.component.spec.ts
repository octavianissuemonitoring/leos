import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';

import { of, Subject } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { NotificationsService } from '@/shared/services/notifications.service';
import { NotificationCardContainerComponent } from './notification-card-container.component';

describe('NotificationCardContainerComponent', () => {
  let component: NotificationCardContainerComponent;
  let fixture: ComponentFixture<NotificationCardContainerComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [NotificationCardContainerComponent],
      imports: [HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: NotificationsService, useValue: { notifications$: new Subject(), isShown$: new Subject(), disableNotifications: jasmine.createSpy('disableNotifications') } },
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
        { provide: AppConfigService, useValue: { config: of({ userAppPermissions: [] }) } },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(NotificationCardContainerComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
