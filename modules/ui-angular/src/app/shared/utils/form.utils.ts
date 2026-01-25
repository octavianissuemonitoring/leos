import {FormGroup} from "@angular/forms";
import {LeosDialogService} from "@/shared/services/leos-dialog.service";

export const validate = (form: FormGroup, dialogService?: LeosDialogService): boolean => {
  form.updateValueAndValidity();
  if (!form.valid) {
    dialogService?.showError(
      'page.workspace.administration.user-info.user-create-error-title',
      'page.workspace.administration.user-info.user-create-error-validation');
    for (const controlKey of Object.keys(form.controls)) {
      const control = form.get(controlKey);
      control?.markAsTouched({onlySelf: true});
    }
  }
  return form.valid;
}
