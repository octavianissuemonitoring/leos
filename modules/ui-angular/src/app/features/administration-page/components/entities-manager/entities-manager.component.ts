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
  public page = 0;
  public pageSize = 10;
  selectedEntity: Entity;
  protected loading = false;

  constructor(private adminService: AdministrationService) {
  }

  ngOnInit(): void {
    this.loadEntities();
    this.updatePagination();
  }

  protected search($event: string) {
    const searchTerm = $event?.toLowerCase().trim();
    this.selectedEntity = null;
    if (!searchTerm) {
      this.paginatedEntities = this.entities;
    } else {
      const filteredEntities = this.entities.filter(entity =>
        entity.name?.toLowerCase().includes(searchTerm)
      );
      this.paginatedEntities = filteredEntities;
    }
  }


  onPageChange(event: EuiPaginationEvent) {
    this.page = event.page;
    this.pageSize = event.pageSize;
    this.updatePagination();
  }

  onEntitySelect(entity: any) {
    this.selectedEntity = entity;
  }

  private updatePagination() {
    const start = this.page * this.pageSize;
    const end = start + this.pageSize;
    this.paginatedEntities = this.entities?.slice(start, end);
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

  protected onDelete(row: any) {

  }
}
