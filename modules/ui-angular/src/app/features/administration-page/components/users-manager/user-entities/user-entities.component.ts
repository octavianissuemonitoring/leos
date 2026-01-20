import {Component, Input, OnInit} from '@angular/core';
import {
  EntitiesTableComponent
} from "@/features/administration-page/components/entities-manager/entities-table/entities-table.component";
import {User, UserEntity} from "@/shared";
import {EuiIconModule} from "@eui/components/eui-icon";
import {EuiButtonModule} from "@eui/components/eui-button";
import {NgIf} from "@angular/common";
import {AdministrationService} from "@/shared/services/administration.service";
import {EuiTableSelectableRowComponent} from "@eui/components/eui-table";

@Component({
  selector: 'app-user-entities',
  standalone: true,
  imports: [
    EntitiesTableComponent,
    EuiIconModule,
    EuiButtonModule,
    NgIf
  ],
  templateUrl: './user-entities.component.html',
  styleUrl: './user-entities.component.scss'
})
export class UserEntitiesComponent implements OnInit {
  private _selectedUser: User;
  get selectedUser(): User {
    return this._selectedUser;
  }
  @Input() set selectedUser(user: User) {
    this._selectedUser = user;
    this.entities = user?.entities || [];
  }
  @Input() availableEntities: UserEntity[];
  @Input() isEditActive = false;
  entities: UserEntity[] = [];

  constructor(private adminService: AdministrationService) {
  }

  ngOnInit(): void {
      this.adminService.getUserEntities().subscribe( entities => {
        this.availableEntities = entities.filter(e => !!e);
      })
  }

  protected addEntityToUser() {

  }

  protected removeEntityFromUser() {

  }
}
