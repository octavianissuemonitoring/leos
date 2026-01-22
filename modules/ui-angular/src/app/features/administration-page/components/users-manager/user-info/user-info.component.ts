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
import {TranslateModule, TranslateService} from "@ngx-translate/core";
import {EuiAppShellService} from "@eui/core";
import {AdministrationService} from "@/shared/services/administration.service";
import {SharedModule} from "@/shared/shared.module";
import {EuiDialogComponent, EuiDialogConfig, EuiDialogService} from "@eui/components/eui-dialog";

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
  @ViewChild('dialog') dialog: EuiDialogComponent;

  private _selectedUser: User;
  rolesGroup: any;
  get selectedUser(): User {
    return this._selectedUser;
  }
  @Input() set selectedUser(user: User) {
    this._selectedUser = user ?? {entities: []} as User;
    this.isEditActive = !!user && !user.login;
    this.buildForm();
    this.loadEntities();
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
  public cardContentStyle = 'height: 22rem';
  public form: FormGroup;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private allEntities: UserEntity[] = [];
  private searchTerm = '';
  availableEntities: UserEntity[] = [];


  constructor(protected adminService: AdministrationService,
              private fb: FormBuilder,
              private asService: EuiAppShellService,
              private dialogService: EuiDialogService,
              private translateService: TranslateService) {}

  ngOnInit(): void {
    this.loadEntities();
  }

  ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.unsubscribe();
  }

  public onToggleEdit(): void {
    this.isEditActive = true;
    if(this.isEditActive) {
      this.loadEntities();
    }
  }

  public buildForm() {
    this.rolesGroup = new FormGroup({});

    for (const role of APPLICATION_ROLES) {
      this.rolesGroup.addControl(role, new FormControl({
        value: this.selectedUser?.roles?.includes(role) || false,
        disabled: !this.isEditActive
      }));
    }
    this.form = this.fb.group({
      firstName: [this.selectedUser?.firstName, [Validators.required]],
      lastName: [this.selectedUser?.lastName, [Validators.required]],
      email: [this.selectedUser?.email, [Validators.required, Validators.email]],
      login: [this.selectedUser?.login, [Validators.required]],
      entities: [this.selectedUser?.entities, []],
      rolesGroup: this.rolesGroup
    });
  }

  protected onSave() {
    this.form.updateValueAndValidity();
    if (this.form.valid) {
      const method: ((user: User) => Observable<User>) =  !!this.selectedUser.login
        ? this.adminService.updateUser
        : this.adminService.createUser;

      method.apply(this.adminService, [this.toModel()]).subscribe({
        next: (updated) => {
          this.selectedUser = updated;
          this.onToggleEdit();
          this.userEditComplete.next(updated);
          const config = new EuiDialogConfig({
            title: this.translateService.instant('page.workspace.administration.user-info.user-create-success-title'),
            content: this.translateService.instant(
              'page.workspace.administration.user-info.user-create-success-content', {
                firstName: this.selectedUser.firstName,
                lastName: this.selectedUser.lastName,
              }),
            typeClass: 'success',
          });
          this.dialogService.openDialog(config);
        },
        error: (error) => {
          const config = new EuiDialogConfig({
            title: this.translateService.instant('page.workspace.administration.user-info.user-create-error-title'),
            content: this.translateService.instant(error.error?.messageKey ?? error.message ?? 'Unknown error'),
            typeClass: 'danger',
          });
          this.dialogService.openDialog(config);
        }
      });
    }
  }

  protected onCancel() {
    this.isEditActive = false;
    this.userEditComplete.next(this.selectedUser);
  }

  protected addEntityToUser() {
    const len = this.availableEntitiesSelect.nativeElement.selectedOptions.length;
    for (let i = 0; i < len; i++) {
      const selectedName = this.availableEntitiesSelect.nativeElement.selectedOptions.item(i).text;
      const selected = this.allEntities.find(e => e.name === selectedName);
      if (selected) {
        this.selectedUser.entities.push(selected);
      }
    }
    this.populateAvailableEntities();
  }

  protected removeEntityFromUser() {
    const len = this.userEntitiesSelect.nativeElement.selectedOptions.length;
    let toRemove: string[] = [];
    for (let i = 0; i < len; i++) {
      toRemove.push(this.userEntitiesSelect.nativeElement.selectedOptions.item(i).text);
    }
    this.selectedUser.entities = (this.selectedUser.entities.filter(e => !toRemove.includes(e.name)));
    this.populateAvailableEntities();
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
      entities: this.selectedUser.entities,
      roles: roles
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
    const selectedEntities = this.selectedUser?.entities ?? [];
    this.availableEntities = this.allEntities
      .filter(e => !selectedEntities.find(se => se.name === e.name))
      .filter(e => !this.searchTerm || e.name.toLowerCase().includes(this.searchTerm.toLowerCase()));
  }
}
