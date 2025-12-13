import {Component, OnInit} from '@angular/core';
import {AdministrationService} from "@/shared/services/administration.service";
import {Entity, User, UserEntity} from "@/shared";
import {EuiPaginationEvent} from "@eui/components/eui-paginator";

@Component({
  selector: 'app-entities-manager',
  templateUrl: './entities-manager.component.html',
  styleUrl: './entities-manager.component.scss',
  providers: [AdministrationService]
})
export class EntitiesManagerComponent implements OnInit {
  public entityPagination: EuiPaginationEvent;
  protected entities: UserEntity[] =  [];
  public paginatedEntities: any[] = [];
  public pageStart = 0;
  public pageSize = 10;
  selectedEntity: UserEntity;
  // selectedEntityUsers: User[];

  constructor(private adminService: AdministrationService) {
  }

  ngOnInit(): void {
    this.adminService.getUserEntities().subscribe(entities => {
      this.entities = entities;
      this.paginatedEntities = entities.slice(this.pageStart, this.pageSize);
    });
  }

  protected search($event: string) {

  }


  public onEntityPageChange(e: EuiPaginationEvent): void {
    this.entityPagination = e;
    this.paginatedEntities = this.entities.slice(
      (e.page * e.pageSize),                  // Start
      (e.page * e.pageSize ) + e.pageSize,    // End
    );
  }

  protected onEntitySelect(row: UserEntity) {
    this.selectedEntity = row;
  }

  protected editEntity() {

  }
}
