import {Component, OnInit} from '@angular/core';
import {AdministrationService} from "@/shared/services/administration.service";
import {Entity} from "@/shared";
import {EuiPaginationEvent} from "@eui/components/eui-paginator";

@Component({
  selector: 'app-entities-manager',
  templateUrl: './entities-manager.component.html',
  styleUrl: './entities-manager.component.scss',
  providers: [AdministrationService]
})
export class EntitiesManagerComponent implements OnInit {
  public entityPagination: EuiPaginationEvent;
  protected entities: Entity[] =  [];
  public paginatedEntities: any[] = [];
  public pageStart = 0;
  public pageSize = 10;
  selectedEntity: Entity;
  protected loading = false;

  constructor(private adminService: AdministrationService) {
  }

  ngOnInit(): void {
    this.loadEntities();
  }

  protected search($event: string) {
    const searchTerm = $event?.toLowerCase().trim();
    this.selectedEntity = null;
    if (!searchTerm) {
      // TODO: Replace assignment of paginatedEntities to enable pagination
      // this.paginatedEntities = this.entities.slice(this.pageStart, this.pageSize);
      this.paginatedEntities = this.entities;
    } else {
      const filteredEntities = this.entities.filter(entity =>
        entity.name?.toLowerCase().includes(searchTerm)
      );
      // TODO: Replace assignment of paginatedEntities to enable pagination
      // this.paginatedEntities = filteredEntities.slice(0, this.pageSize);
      this.paginatedEntities = filteredEntities;
    }
  }


  public onPageChange(e: EuiPaginationEvent): void {
    this.entityPagination = e;
    this.paginatedEntities = this.entities.slice(
      (e.page * e.pageSize),                  // Start
      (e.page * e.pageSize ) + e.pageSize,    // End
    );
  }

  protected onEntitySelect(row: Entity) {
    this.selectedEntity = row;
  }

  protected editEntity() {
    // TODO
  }

  protected addEntity() {
    this.selectedEntity = {name: undefined, id: undefined, organizationName: undefined};
  }

  protected loadEntities() {
    this.adminService.getUserEntities().subscribe(entities => {
      this.entities = entities;
      // TODO: Replace assignment of paginatiedEntities to enable pagination
      // this.paginatedEntities = entities.slice(this.pageStart, this.pageSize);
      this.paginatedEntities = entities;
    });
  }

  protected onEntityDelete($event: any) {
    // TODO
  }
}
