import {Component, Input, NgModule, OnDestroy, OnInit} from '@angular/core';
import {FormGroup, FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import { Subject } from 'rxjs';
import { markFormGroupTouched, EuiAppShellService } from '@eui/core';
import { CommonModule } from '@angular/common';
import { EuiCardModule } from '@eui/components/eui-card';
import { EuiButtonModule } from '@eui/components/eui-button';
import { EuiEditorModule } from '@eui/components/externals/eui-editor';
import { EuiChipModule } from '@eui/components/eui-chip';
import { EuiIconModule } from '@eui/components/eui-icon';
import { EuiLabelModule } from '@eui/components/eui-label';
import { EuiTooltipDirectiveModule } from '@eui/components/directives';
import {User} from "@/shared";
import {EuiAllModule} from "@eui/components";
import {TranslateModule} from "@ngx-translate/core";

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
    TranslateModule
  ],
  templateUrl: './user-info.component.html',
  styleUrl: './user-info.component.scss'
})
export class UserInfoComponent implements OnInit {

  private _selectedUser: User;
  get selectedUser(): User {
    return this._selectedUser;
  }
  @Input() set selectedUser(user: User) {
    this._selectedUser = user;
    this.buildForm();
  }

  public isEditActive = false;
  public cardTitle = 'USER INFO';
  public cardContentStyle = 'height: 22rem';

  public placeholder = 'Compose an epic...';
  public form: FormGroup;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor( private fb: FormBuilder,
               public asService: EuiAppShellService ) {}

  ngOnInit(): void {
    // Get screen dimmer state and assign to isEditActive
    this.asService.state$.subscribe((state) => {
      this.isEditActive = state.isDimmerActive;
    });
    this.buildForm();
  }

  ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.unsubscribe();
  }

  public onToggleEdit(): void {
    this.isEditActive = !this.isEditActive;
    this.asService.dimmerActiveToggle();
  }

  public buildForm() {
    this.form = this.fb.group({
      firstName: [this.selectedUser?.firstName, [Validators.required]],
      lastName: [this.selectedUser?.lastName, [Validators.required]],
      email: [this.selectedUser?.email, [Validators.required]],
      login: [this.selectedUser?.login, [Validators.required]],
      entities: [this.selectedUser?.entities, [Validators.required]],
    });
  }
}
