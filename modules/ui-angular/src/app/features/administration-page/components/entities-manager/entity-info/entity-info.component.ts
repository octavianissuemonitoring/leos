import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {Entity, User} from "@/shared";
import {EuiPaginationEvent} from "@eui/components/eui-paginator";
import {EuiButtonModule} from "@eui/components/eui-button";
import {SharedModule} from "@/shared/shared.module";
import {TranslateModule, TranslateService} from "@ngx-translate/core";
import {AdministrationService} from "@/shared/services/administration.service";
import {CommonModule} from "@angular/common";
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {LeosDialogService} from "@/shared/services/leos-dialog.service";
import {validate} from "@/shared/utils/form.utils";
import {UserService} from "@eui/core";

@Component({
  selector: 'app-entity-info',
  standalone: true,
  imports: [
    EuiButtonModule,
    SharedModule,
    TranslateModule,
    CommonModule,
    ReactiveFormsModule
  ],
  templateUrl: './entity-info.component.html',
  styleUrl: './entity-info.component.scss'
})
export class EntityInfoComponent implements OnInit {

  @Output() onEntityAdded = new EventEmitter<Entity>();

  @Input() users: User[] = [];
  public pagination: EuiPaginationEvent;
  public entityForm: FormGroup;

  private _selectedEntity: Entity;
  @Input() set selectedEntity(value: Entity) {
    this._selectedEntity = value;
    if (!!value) {
      this.entityForm.patchValue(value);
      if (value.id === undefined) {
        this.editing = true;
        this.users = [];
        this.paginatedUsers = [];
      } else {
        this.editing = false;
        this.loading = true;
        this.users = [];
        this.paginatedUsers = [];
        this.adminService.getEntityUsers(value.id).subscribe(users => {
          this.users = users;
          this.paginatedUsers = users.slice(this.pageStart, this.pageSize);
          this.loading = false;
        });
      }
    }
  }
  get selectedEntity(): Entity {
    return this._selectedEntity;
  }

  protected entities: Entity[] =  [];
  public pageStart = 0;
  public pageSize = 10;
  public paginatedUsers: any[] = [];
  protected loading = false;
  protected editing = false;

  protected currentUser: User;

  public cardContentStyle = 'height: 22rem';

  constructor(private adminService: AdministrationService,
              private fb: FormBuilder,
              private dialogService: LeosDialogService,
              private translateService: TranslateService,
              private userService: UserService) {
    this.entityForm = this.fb.group({
      name: ['', [Validators.required, Validators.pattern(/^[a-zA-Z0-9_]{1,50}$/)]]
    });
  }

  ngOnInit(): void {
      this.userService.getState().subscribe(state => {
        this.currentUser = state as unknown as User;
      })
  }

  public onPageChange(e: EuiPaginationEvent): void {
    this.pagination = e;
    this.paginatedUsers = this.users.slice(
      (e.page * e.pageSize),                  // Start
      (e.page * e.pageSize ) + e.pageSize,    // End
    );
  }

  protected onSave() {
    if (!this.editing) {
      this.editing = true;
    } else if (validate(this.entityForm, this.dialogService)) {
      this.editing = false;
      if (this.entityForm.valid) {
        this.selectedEntity = this.entityForm.value;
        this.adminService.addEntity(this.selectedEntity).subscribe({
          next: (entity: Entity) => {
            this.selectedEntity = entity;
            this.onEntityAdded.emit(entity);
            this.dialogService.showSuccess(
              'page.workspace.administration.entity-info.entity-create-success-title',
              'page.workspace.administration.entity-info.entity-create-success-content',
              {entityName: this.selectedEntity.name});
          },
          error: (error) => {
            this.dialogService.showError(
              'page.workspace.administration.entity-info.entity-create-error-title',
              error.error?.messageKey ?? error.message ?? this.translateService.instant('global.actions.unknown-error'),
              true);
          }
        });
      }
    }
  }

  protected cancelEdit() {
    this.editing = false;
    this.selectedEntity = undefined;
  }

  public onToggleEdit(): void {
    this.editing = !this.editing;
    // if(this.editing) {
    //   this.loadEntities();
    // }
  }

  onCancel() {
    this.editing = false;
  }
}
