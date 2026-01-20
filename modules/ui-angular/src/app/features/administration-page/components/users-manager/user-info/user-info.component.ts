import {Component, Input, OnDestroy, OnInit, Output, EventEmitter, ViewChild, ElementRef} from '@angular/core';
import {FormGroup, FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {Observable, Subject} from 'rxjs';
import { CommonModule } from '@angular/common';
import { EuiCardModule } from '@eui/components/eui-card';
import { EuiButtonModule } from '@eui/components/eui-button';
import { EuiEditorModule } from '@eui/components/externals/eui-editor';
import { EuiChipModule } from '@eui/components/eui-chip';
import { EuiIconModule } from '@eui/components/eui-icon';
import { EuiLabelModule } from '@eui/components/eui-label';
import {User, UserEntity} from "@/shared";
import {EuiAllModule} from "@eui/components";
import {TranslateModule} from "@ngx-translate/core";
import {EuiAppShellService} from "@eui/core";
import {AdministrationService} from "@/shared/services/administration.service";
import {
  UserEntitiesComponent
} from "@/features/administration-page/components/users-manager/user-entities/user-entities.component";
import {
  EntitiesTableComponent
} from "@/features/administration-page/components/entities-manager/entities-table/entities-table.component";
import {EuiSelectComponent} from "@eui/components/eui-select";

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
    UserEntitiesComponent,
    EntitiesTableComponent
  ],
  templateUrl: './user-info.component.html',
  styleUrl: './user-info.component.scss'
})
export class UserInfoComponent implements OnInit, OnDestroy {

  @ViewChild('userEntitiesSelect') userEntitiesSelect: ElementRef<HTMLSelectElement>;
  @ViewChild('availableEntitiesSelect') availableEntitiesSelect: ElementRef<HTMLSelectElement>;


  private _selectedUser: User;
  get selectedUser(): User {
    return this._selectedUser;
  }
  @Input() set selectedUser(user: User) {
    this._selectedUser = user;
    this.isEditActive = !!user && !user.login;
    this.populateAvailableEntities(this.selectedUser?.entities);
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
  allAvailableEntities: UserEntity[] = [];
  availableEntities: UserEntity[] = [];

  constructor(private adminService: AdministrationService,
              private fb: FormBuilder,
              public asService: EuiAppShellService ) {}

  ngOnInit(): void {
    this.adminService.getUserEntities().subscribe( entities => {
      this.allAvailableEntities = entities;
    });
    this.buildForm();
  }

  populateAvailableEntities(selectedEntities?: UserEntity[]) {
    this.availableEntities = this.allAvailableEntities.filter(
      e => !selectedEntities.find(se => se.name === e.name));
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
    this.form.get('entities').valueChanges.subscribe((entities) => {
      this.populateAvailableEntities(entities)
    })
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

  protected addEntityToUser() {
    const len = this.availableEntitiesSelect.nativeElement.selectedOptions.length;
    for (let i = 0; i < len; i++) {
      const selected = this.availableEntitiesSelect.nativeElement.selectedOptions.item(i).value as unknown as UserEntity;
      this.selectedUser.entities.push(selected);
    }
  }

  protected removeEntityFromUser() {
    const len = this.userEntitiesSelect.nativeElement.selectedOptions.length;
    let toRemove: string[] = [];
    for (let i = 0; i < len; i++) {
      toRemove.push(this.userEntitiesSelect.nativeElement.selectedOptions.item(i).text);
      // this.selectedUser.entities.splice(this.selectedUser.entities.indexOf(selected), 1);
    }


    this.selectedUser.entities = (this.selectedUser.entities.filter(e => !toRemove.includes(e.name)));
  }

  protected onUserEntitiesSelectionChange($event: Event) {
    console.log($event);
  }

  protected onAvailableEntitiesSelectionChange($event: Event) {
    console.log($event);
  }
}
