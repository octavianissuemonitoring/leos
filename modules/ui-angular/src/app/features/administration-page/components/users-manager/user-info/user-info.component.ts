import {
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnDestroy,
  OnInit,
  Output,
  ViewChild,
} from '@angular/core';
import {FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {Observable, Subject} from 'rxjs';
import {CommonModule} from '@angular/common';
import {EuiCardModule} from '@eui/components/eui-card';
import {EuiButtonModule} from '@eui/components/eui-button';
import {EuiEditorModule} from '@eui/components/externals/eui-editor';
import {EuiChipModule} from '@eui/components/eui-chip';
import {EuiIconModule} from '@eui/components/eui-icon';
import {EuiLabelModule} from '@eui/components/eui-label';
import {APPLICATION_ROLES, User, UserEntity} from "@/shared";
import {EuiAllModule} from "@eui/components";
import {TranslateModule} from "@ngx-translate/core";
import {EuiAppShellService} from "@eui/core";
import {AdministrationService} from "@/shared/services/administration.service";
import {SharedModule} from "@/shared/shared.module";
import {LeosDialogService} from "@/shared/services/leos-dialog.service";
import {validate} from "@/shared/utils/form.utils";

@Component({
  selector: 'app-user-info',
  standalone: true,
  imports: [
    EuiAllModule,
    CommonModule,
    ReactiveFormsModule,
    EuiCardModule,
    EuiButtonModule,
    EuiEditorModule,
    EuiChipModule,
    EuiIconModule,
    EuiLabelModule,
    TranslateModule,
    SharedModule
  ],
  templateUrl: './user-info.component.html',
  styleUrl: './user-info.component.scss',
})
export class UserInfoComponent implements OnInit, OnDestroy {

  protected readonly APPLICATION_ROLES = APPLICATION_ROLES.filter(role => role !== 'USER');

  @ViewChild('userEntitiesSelect') userEntitiesSelect: ElementRef<HTMLSelectElement>;
  @ViewChild('availableEntitiesSelect') availableEntitiesSelect: ElementRef<HTMLSelectElement>;

  private _selectedUser: User;
  rolesGroup: any;
  get selectedUser(): User {
    return this._selectedUser;
  }
  @Input() set selectedUser(user: User) {
    this._selectedUser = user;
    this.isEditActive = !user || !user.login;
    this.buildForm();
  }

  @Output() public userEditComplete = new EventEmitter<User>();

  public _isEditActive = false;
  public get isEditActive(): boolean {
    return this._isEditActive;
  }
  public set isEditActive(value: boolean) {
    this._isEditActive = value;
    setTimeout(() => this.asService.setDimmerActiveState(this.isEditActive), 1);
  }
  public form: FormGroup;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private allEntities: UserEntity[] = [];
  private searchTerm = '';
  availableEntities = new Map<string, UserEntity>();
  selectedEntities = new Map<string, UserEntity>();

  get availableEntitiesArray() {
    return Array.from(this.availableEntities.values());
  }

  get selectedEntitiesArray() {
    return Array.from(this.selectedEntities.values());
  }

  constructor(protected adminService: AdministrationService,
              private fb: FormBuilder,
              private asService: EuiAppShellService,
              private dialogService: LeosDialogService) {}

  ngOnInit(): void {
    this.buildForm()
  }


  ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.unsubscribe();
  }

  public onToggleEdit(): void {
    this.isEditActive = true;
  }

  public buildForm() {
    this.loadEntities();
    this.rolesGroup = new FormGroup({});

    for (const role of APPLICATION_ROLES) {
      this.rolesGroup.addControl(role, new FormControl({
        value: this.selectedUser?.roles?.includes(role) || false,
        disabled: !this.isEditActive
      }));
    }
    this.form = this.fb.group({
      firstName: ['', [Validators.required, Validators.maxLength(50), Validators.pattern(/^[\p{L}\s'-]+$/u)]],
      lastName: ['', [Validators.required, Validators.maxLength(50), Validators.pattern(/^[\p{L}\s'-]+$/u)]],
      email: ['', [Validators.required, Validators.email]],
      login: ['', [Validators.required, Validators.maxLength(50), Validators.pattern(/^\w+$/)]],
      rolesGroup: this.rolesGroup
    });
    this.selectedEntities.clear();
    this.selectedUser?.entities?.forEach(e => this.selectedEntities.set(e.id, e));
    this.form?.patchValue(this.selectedUser?.login ? this.selectedUser : {
      firstName: '',
      lastName: '',
      email: '',
      login: '',
      roles: [],
      entities: []
    });
  }

  protected onSave() {
    if (validate(this.form, this.dialogService)) {
      const method: ((user: User) => Observable<User>) = !!this.selectedUser.login
        ? this.adminService.updateUser
        : this.adminService.createUser;
      method.apply(this.adminService, [this.toModel()]).subscribe({
        next: (updated) => {
          this.selectedUser = updated;
          this.onToggleEdit();
          this.userEditComplete.next(updated);
          this.dialogService.showSuccess(
            'page.workspace.administration.user-info.user-create-success-title',
            'page.workspace.administration.user-info.user-create-success-content',
            {firstName: this.selectedUser.firstName, lastName: this.selectedUser.lastName});
        },
        error: (error) => {
          this.dialogService.showError(
            'page.workspace.administration.user-info.user-create-error-title',
            error.error?.messageKey ?? error.message ?? 'global.actions.unknown-error',
            {},
            true);
        }
      });
    }
  }

  protected onCancel() {
    this.isEditActive = false;
    this.userEditComplete.next(null);
  }

  protected addEntityToUser() {
    const len = this.availableEntitiesSelect.nativeElement.selectedOptions.length;
    for (let i = 0; i < len; i++) {
      const selectedId = this.availableEntitiesSelect.nativeElement.selectedOptions.item(i).value;
      this.selectedEntities.set(selectedId, this.availableEntities.get(selectedId));
      this.availableEntities.delete(selectedId);
    }
  }

  protected removeEntityFromUser() {
    const len = this.userEntitiesSelect.nativeElement.selectedOptions.length;
    for (let i = 0; i < len; i++) {
      const selectedId = this.userEntitiesSelect.nativeElement.selectedOptions.item(i).value;
      this.availableEntities.set(selectedId, this.selectedEntities.get(selectedId));
      this.selectedEntities.delete(selectedId);
    }
  }

  protected searchEntities(searchTerm: string) {
    this.searchTerm = searchTerm;
    this.populateAvailableEntities();
  }

  private toModel(): User {
    const roles = Object.keys(this.rolesGroup.controls)
      .filter(role => this.rolesGroup.get(role)?.value)
      .map(role => role);

    return {
      ...this.form.value,
      entities: (this.selectedEntities.values() as any).toArray(),
      roles: roles,
      rolesGroup: undefined
    } as User;
  }

  private loadEntities() {
    this.searchTerm = '';
    this.adminService.getUserEntities().subscribe( entities => {
      this.allEntities = entities;
      this.populateAvailableEntities();
    });
  }

  private populateAvailableEntities() {
    this.availableEntities.clear();
    this.allEntities
      .filter(e => !this.selectedEntities.has(e.id))
      .filter(e => !this.searchTerm || e.name.toLowerCase().includes(this.searchTerm.toLowerCase()))
      .forEach(e => this.availableEntities.set(e.id, e));
  }
}
