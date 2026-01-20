import {Component, Input, OnDestroy, OnInit, Output, EventEmitter} from '@angular/core';
import {FormGroup, FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {Observable, Subject} from 'rxjs';
import { CommonModule } from '@angular/common';
import { EuiCardModule } from '@eui/components/eui-card';
import { EuiButtonModule } from '@eui/components/eui-button';
import { EuiEditorModule } from '@eui/components/externals/eui-editor';
import { EuiChipModule } from '@eui/components/eui-chip';
import { EuiIconModule } from '@eui/components/eui-icon';
import { EuiLabelModule } from '@eui/components/eui-label';
import {User} from "@/shared";
import {EuiAllModule} from "@eui/components";
import {TranslateModule} from "@ngx-translate/core";
import {EuiAppShellService} from "@eui/core";
import {AdministrationService} from "@/shared/services/administration.service";
import {
  UserEntitiesComponent
} from "@/features/administration-page/components/users-manager/user-entities/user-entities.component";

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
    UserEntitiesComponent
  ],
  templateUrl: './user-info.component.html',
  styleUrl: './user-info.component.scss'
})
export class UserInfoComponent implements OnInit, OnDestroy {

  private _selectedUser: User;
  get selectedUser(): User {
    return this._selectedUser;
  }
  @Input() set selectedUser(user: User) {
    this._selectedUser = user;
    this.isEditActive = !!user && !user.login;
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
  public cardContentStyle = 'height: 22rem';
  public form: FormGroup;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private adminService: AdministrationService,
              private fb: FormBuilder,
              public asService: EuiAppShellService ) {}

  ngOnInit(): void {
    this.buildForm();
  }

  ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.unsubscribe();
  }

  public onToggleEdit(): void {
    this.isEditActive = true;
  }

  public buildForm() {
    this.form = this.fb.group({
      firstName: [this.selectedUser?.firstName, [Validators.required]],
      lastName: [this.selectedUser?.lastName, [Validators.required]],
      email: [this.selectedUser?.email, [Validators.required, Validators.email]],
      login: [this.selectedUser?.login, [Validators.required]],
      entities: [this.selectedUser?.entities, []],
    });
  }

  protected onSave() {
    this.form.updateValueAndValidity();
    if (this.form.valid) {
      const method: ((user: User) => Observable<User>) =  !!this.selectedUser.login
        ? this.adminService.updateUser
        : this.adminService.createUser;

      method.apply(this.adminService, [this.form.value]).subscribe((updated) => {
        this.selectedUser = updated;
        this.onToggleEdit();
        this.userEditComplete.next(updated);
      });
    }
  }

  protected onCancel() {
    this.isEditActive = false;
    this.userEditComplete.next(this.selectedUser);
  }
}
