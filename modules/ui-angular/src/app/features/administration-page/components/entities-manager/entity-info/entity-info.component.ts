import {Component, Input} from '@angular/core';
import {User, UserEntity} from "@/shared";
import {EuiPaginationEvent} from "@eui/components/eui-paginator";
import {EuiButtonModule} from "@eui/components/eui-button";
import {SharedModule} from "@/shared/shared.module";
import {TranslateModule} from "@ngx-translate/core";
import {AdministrationService} from "@/shared/services/administration.service";
import {CommonModule} from "@angular/common";

@Component({
  selector: 'app-entity-info',
  standalone: true,
  imports: [
    EuiButtonModule,
    SharedModule,
    TranslateModule,
    CommonModule
  ],
  templateUrl: './entity-info.component.html',
  styleUrl: './entity-info.component.scss'
})
export class EntityInfoComponent {

  @Input() users: User[] = [];
  public pagination: EuiPaginationEvent;

  private _selectedEntity: UserEntity;
  @Input() set selectedEntity(value: UserEntity) {
    this._selectedEntity = value;
    if (!!value) {
      this.adminService.getEntityUsers(value.id).subscribe(users => {
        this.users = users;
        this.paginatedUsers = users.slice(this.pageStart, this.pageSize);
      })
    }
  }
  get selectedEntity(): UserEntity {
    return this._selectedEntity;
  }

  protected entities: UserEntity[] =  [];

  public pageStart = 0;
  public pageSize = 10;
  public paginatedUsers: any[] = [];


  constructor(private adminService: AdministrationService) {
  }


  public onPageChange(e: EuiPaginationEvent): void {
    this.pagination = e;
    this.paginatedUsers = this.users.slice(
      (e.page * e.pageSize),                  // Start
      (e.page * e.pageSize ) + e.pageSize,    // End
    );
  }







  protected editEntity() {
    // TODO
  }

}
