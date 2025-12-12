import {Component, OnInit} from '@angular/core';
import {AdministrationService} from "@/shared/services/administration.service";
import {UserEntity} from "@/shared";
import {EuiPaginationEvent} from "@eui/components/eui-paginator";

@Component({
  selector: 'app-entities-manager',
  templateUrl: './entities-manager.component.html',
  styleUrl: './entities-manager.component.scss',
  providers: [AdministrationService]
})
export class EntitiesManagerComponent implements OnInit {
  public pagination: EuiPaginationEvent;
  protected entities: UserEntity[] =  [];
  public paginatedItems: any[] = [];
  public pageStart = 0;
  public pageSize = 10;

  constructor(private adminService: AdministrationService) {
  }

  ngOnInit(): void {
    this.adminService.getUserEntities().subscribe(entities => {
      this.entities = entities;
      this.paginatedItems = entities.slice(this.pageStart, this.pageSize);
    });
  }

  protected search($event: string) {

  }


  public onPageChange(e: EuiPaginationEvent): void {
    this.pagination = e;
    this.paginatedItems = this.entities.slice(
      (e.page * e.pageSize),                  // Start
      (e.page * e.pageSize ) + e.pageSize,    // End
    );
  }
}
