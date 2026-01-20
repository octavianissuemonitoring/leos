import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { EuiAllModule } from '@eui/components';
import { EuiPaginationEvent } from '@eui/components/eui-paginator';
import {UserEntity} from "@/shared";

@Component({
  selector: 'app-entities-table',
  standalone: true,
  imports: [CommonModule, TranslateModule, EuiAllModule],
  templateUrl: './entities-table.component.html',
  styleUrls: ['./entities-table.component.scss']
})
export class EntitiesTableComponent implements OnInit {
  @Input() selectable = false;
  @Input() entities: any[] = [];
  @Input() showActions = true;
  @Output() entitySelect = new EventEmitter<any>();
  @Output() entityDelete = new EventEmitter<any>();



  public paginatedEntities: any[] = [];
  public pageSize = 10;
  public page = 0;

  selectedEntity: UserEntity;

  ngOnInit() {
    this.updatePagination();
  }

  ngOnChanges() {
    this.updatePagination();
  }

  onPageChange(event: EuiPaginationEvent) {
    this.page = event.page;
    this.pageSize = event.pageSize;
    this.updatePagination();
  }

  onEntitySelect(entity: any) {
    this.selectedEntity = entity;
    this.entitySelect.emit(entity);
  }

  onDelete(entity: any) {
    this.entityDelete.emit(entity);
  }

  private updatePagination() {
    const start = this.page * this.pageSize;
    const end = start + this.pageSize;
    this.paginatedEntities = this.entities?.slice(start, end);
  }

  protected onRowsSelected($event: any[]) {

  }
}
