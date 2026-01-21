import {Component, OnInit, ViewChild} from '@angular/core';
import {AdministrationService} from "@/shared/services/administration.service";
import {User} from "@/shared";
import {EuiPaginationEvent} from "@eui/components/eui-paginator";
import {SortEvent} from "@eui/components/eui-table";
import {EuiPagination} from "@eui/base";

@Component({
  selector: 'app-users-manager',
  templateUrl: './users-manager.component.html',
  styleUrl: './users-manager.component.scss',
  providers: [AdministrationService]
})
export class UsersManagerComponent implements OnInit {

  query: string = '';
  users: User[] = [];
  page = 0;
  pageSize = 10;
  totalElements: number = 0;
  loading = false;
  selectedUser: User;


  constructor(private adminService: AdministrationService) {
  }

  ngOnInit(): void {
    this.search('');
  }

  protected search(event: string, page = 0, sortBy = 'lastName', sortOrder = 'asc') {
    this.query = event ?? '';
    this.loading = true;
    this.selectedUser = null;
    this.page = page;
    this.adminService.searchUsers(this.query, this.page, this.pageSize, sortBy, sortOrder)
      .subscribe((response) => {
        this.users = response.content;
        this.page = response.number;
        this.totalElements = response.totalElements;
        this.loading = false;
      });
  }

  protected addUser() {
    this.selectedUser = {entities: []} as User;
  }

  protected onUserSelect(row: any) {
    this.selectedUser = row;
  }

  protected onPageChange(event: EuiPaginationEvent) {
    this.pageSize = event.pageSize;
    this.search(this.query, event.page);
  }

  sortChanged(event: SortEvent) {
    this.search(this.query, this.page, event.sort, event.order);
  }

  protected onUserEditComplete(user: User) {
    if (!user?.login) {
      this.selectedUser = null;
    } else {
      this.selectedUser = user;
    }
  }
}
