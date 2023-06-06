import { Injectable } from '@angular/core';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { UxAppShellService } from '@eui/core';
import { TranslateService } from '@ngx-translate/core';

@Injectable({
  providedIn: 'root',
})
export class NotificationDisplayService {


  constructor(
    private translateService: TranslateService,
    private uxAppShellService: UxAppShellService,
    private euiDialogService: EuiDialogService,
  ) {

  }
}
