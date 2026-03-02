import {Component, EventEmitter, Input, Output} from '@angular/core';
import {Entity, User} from "@/shared";
import {EuiPaginationEvent} from "@eui/components/eui-paginator";
import {EuiButtonModule} from "@eui/components/eui-button";
import {SharedModule} from "@/shared/shared.module";
import {TranslateModule} from "@ngx-translate/core";
import {AdministrationService} from "@/shared/services/administration.service";
import {CommonModule} from "@angular/common";
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {LeosDialogService} from "@/shared/services/leos-dialog.service";
import {validate} from "@/shared/utils/form.utils";
import {SortEvent} from "@eui/components/eui-table";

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

  @Output() onEntityAdded = new EventEmitter<Entity>();

  @Input() users: User[] = [];
  public pagination: EuiPaginationEvent;
  public entityForm: FormGroup;

  private _selectedEntity: Entity;
  page = 0;
  pageSize = 10;
  sort: string = 'lastName';
  order: string = 'asc';
  totalElements: number = 0;

  private firstFromPageChange = true;
  private firstFromSortChange = true;


  @Input() set selectedEntity(value: Entity) {
    this._selectedEntity = value;
    if (!!value) {
      this.entityForm.patchValue(value);
      if (value.id === undefined) {
        this.editing = true;
        this.users = [];
      } else {
        this.editing = false;
        this.loading = true;
        this.users = [];
        this.loadUsers();
      }
    }
  }
  get selectedEntity(): Entity {
    return this._selectedEntity;
  }

  protected entities: Entity[] =  [];
  protected loading = false;
  protected editing = false;

  constructor(private adminService: AdministrationService,
              private fb: FormBuilder,
              private dialogService: LeosDialogService) {
    this.entityForm = this.fb.group({
      name: ['', [Validators.required, Validators.pattern(/^([a-zA-Z0-9_])+(\.?[a-zA-Z0-9_])*$/)]]
    });
  }

  private loadUsers() {
    this.adminService.getEntityUsers(this.selectedEntity.id, this.page, this.pageSize, this.sort, this.order)
      .subscribe((response) => {
        this.users = response.content;
        this.page = response.number;
        this.totalElements = response.totalElements;
        this.loading = false;
      });
  }

  protected onPageChange(event: EuiPaginationEvent) {
    this.page = event.page;
    this.pageSize = event.pageSize;
    if (this.firstFromPageChange) {
      // workaround for fake event at page load
      this.firstFromPageChange = false;
    } else {
      this.loadUsers();
    }
  }

  sortChanged(event: SortEvent) {
    this.sort = event.sort;
    this.order = event.order;
    if (this.firstFromSortChange) {
      // workaround for fake event at page load
      this.firstFromSortChange = false;
    } else {
      this.loadUsers();
    }
  }

  protected editSaveEntity() {
    if (validate(this.entityForm, {
      service: this.dialogService,
      title: 'page.workspace.administration.entity-info.entity-create-error-title',
      content: 'page.workspace.administration.entity-info.entity-create-error-validation'
    })) {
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
              error.error?.message ?? error.message ?? 'global.actions.unknown-error',
              {},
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
}
