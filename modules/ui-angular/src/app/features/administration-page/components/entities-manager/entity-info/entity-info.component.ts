import {Component, EventEmitter, Input, Output, ViewChild} from '@angular/core';
import {Entity, User} from "@/shared";
import {EuiPaginationEvent} from "@eui/components/eui-paginator";
import {EuiButtonModule} from "@eui/components/eui-button";
import {SharedModule} from "@/shared/shared.module";
import {TranslateModule, TranslateService} from "@ngx-translate/core";
import {AdministrationService} from "@/shared/services/administration.service";
import {CommonModule} from "@angular/common";
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {EuiDialogComponent, EuiDialogConfig, EuiDialogService} from "@eui/components/eui-dialog";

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
export class EntityInfoComponent {

  @ViewChild('dialog') dialog: EuiDialogComponent;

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

  constructor(private adminService: AdministrationService,
              private fb: FormBuilder,
              private dialogService: EuiDialogService,
              private translateService: TranslateService) {
    this.entityForm = this.fb.group({
      name: ['', [Validators.required, Validators.pattern(/\S+/)]]
    });
  }

  public onPageChange(e: EuiPaginationEvent): void {
    this.pagination = e;
    this.paginatedUsers = this.users.slice(
      (e.page * e.pageSize),                  // Start
      (e.page * e.pageSize ) + e.pageSize,    // End
    );
  }

  protected editSaveEntity() {
    this.entityForm.updateValueAndValidity();
    if (this.editing && this.entityForm.valid) {
      this.editing = false;
      if (this.entityForm.valid) {
        this.selectedEntity = this.entityForm.value;
        this.adminService.addEntity(this.selectedEntity).subscribe({
          next: (entity: Entity) => {
            this.selectedEntity = entity;
            this.onEntityAdded.emit(entity);
            const config = new EuiDialogConfig({
              title: this.translateService.instant('page.workspace.administration.entity-info.entity-create-success-title'),
              content: this.translateService.instant('page.workspace.administration.entity-info.entity-create-success-content', {entityName: this.selectedEntity.name}),
              typeClass: 'success',
            });
            this.dialogService.openDialog(config);
          },
          error: (error) => {

            const config = new EuiDialogConfig({
              title: this.translateService.instant('page.workspace.administration.entity-info.entity-create-error-title'),
              content: this.translateService.instant(error.error.messageKey),
              typeClass: 'danger',
            });
            this.dialogService.openDialog(config);
          }
        });
      }
    }
  }

  protected cancelEdit() {
    this.editing = false;
    this.selectedEntity = undefined;
  }
}
