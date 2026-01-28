import { Injectable } from '@angular/core';
import {EuiDialogConfig, EuiDialogService} from "@eui/components/eui-dialog";
import {TranslateService} from "@ngx-translate/core";

@Injectable({
  providedIn: 'root'
})
export class LeosDialogService {

  constructor(private dialogService: EuiDialogService,
              private translateService: TranslateService) { }

  public showMessage(typeClass: 'primary' | 'secondary' | 'info' | 'success' | 'warning' | 'danger' | 'accent',
                     title: string,
                     message: string) : void {
    const config = new EuiDialogConfig({
      title: this.translateService.instant(title),
      content: this.translateService.instant(message),
      typeClass: typeClass,
    });
    this.dialogService.openDialog(config);
  }

  public showSuccess(title: string, message: string) : void {
    this.showMessage('success', title, message);
  }

  public showError(title: string, message: string) : void {
    this.showMessage('danger', title, message);
  }
}
