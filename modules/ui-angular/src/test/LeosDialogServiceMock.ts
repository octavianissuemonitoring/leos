import {LeosDialogService} from "@/shared/services/leos-dialog.service";


export interface LeosDialogServiceMock extends jasmine.SpyObj<LeosDialogService> {}

export function createLeosDialogServiceMock(): LeosDialogServiceMock {
  return jasmine.createSpyObj<LeosDialogService>('LeosDialogService', [
    'showError',
    'showSuccess'
  ]);
}
