import { Component, OnDestroy, OnInit } from '@angular/core';
import { NotificationsService } from '../services/notifications.service';
import { Observable, Subject } from 'rxjs';
import { AppConfigService } from '@/core/services/app-config.service';
import { CreateProposalService } from '../services/create-proposal.service';
import { EuiDialogConfig, EuiDialogService } from '@eui/components/eui-dialog';
import { NotificationUploadWizardComponent } from '../components/notification-upload-wizard/notification-upload-wizard.component';
import { TranslateService } from '@ngx-translate/core';
import { Notification } from '../models/notification.model';

@Component({
  selector: 'app-notification-card-container',
  templateUrl: './notification-card-container.component.html',
  styleUrls: ['./notification-card-container.component.scss'],
})
export class NotificationCardContainerComponent implements OnInit, OnDestroy {
  isNotificationsShown: boolean = false;
  notifications: Notification[] = [
    {
      start: '2024-03-20T09:00:00Z',
      end: '2024-03-20T11:00:00Z',
      newsTimestamp: 1647889200,
      title: 'Notification 1',
      body: 'This is the body of notification 1.',
    },
    {
      start: '2024-03-21T09:00:00Z',
      end: '2024-03-21T11:00:00Z',
      newsTimestamp: 1647975600,
      title: 'Notification 2',
      body: 'This is the body of notification 2.',
    },
    {
      start: '2024-03-22T09:00:00Z',
      end: '2024-03-22T11:00:00Z',
      newsTimestamp: 1648062000,
      title: 'Notification 3',
      body: 'This is the body of notification 3.',
    },
  ];

  private destroy$: Subject<any> = new Subject();
  canUpload = false;
  constructor(
    private notifcationService: NotificationsService,
    protected euiDialogService: EuiDialogService,
    private translateService: TranslateService,
    private appConfig: AppConfigService,
  ) {}

  ngOnInit(): void {
    this.notifcationService.isShown$.subscribe((isShown) => {
      this.isNotificationsShown = isShown;
    });
    //This will be uncommented when the BE endpoints get implemented.
    // this.notifcationService.fetchNotifications().subscribe((notifications) => {
    //   this.notifications = notifications;
    // });
    this.setPermissions();
  }

  ngOnDestroy(): void {
    this.notifcationService.disableNotifications();
    this.destroy$.next(null);
    this.destroy$.complete();
  }

  toggleNotificationVisibility() {
    this.notifcationService.toggleNotifications();
  }

  openNotificationUploadDialog() {
    const dialog = this.euiDialogService.openDialog(
      new EuiDialogConfig({
        dialogId: 'upload-id',
        title: this.translateService.instant('page.workspace.upload.title'),
        bodyComponent: {
          component: NotificationUploadWizardComponent,
          config: {
            closeDialog: () => this.euiDialogService.closeDialog(dialog.id),
          },
        },
        hasFooter: false,
      }),
    );
  }

  private setPermissions() {
    this.appConfig.config.subscribe((config) => {
      const CAN_UPLOAD = config.userAppPermissions.includes('CAN_UPLOAD');
      this.canUpload = CAN_UPLOAD;
    });
  }
}
