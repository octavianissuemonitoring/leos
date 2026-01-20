import {Component, Input} from '@angular/core';
import {
  EntitiesTableComponent
} from "@/features/administration-page/components/entities-manager/entities-table/entities-table.component";
import {User, UserEntity} from "@/shared";
import {EuiIconModule} from "@eui/components/eui-icon";
import {EuiButtonModule} from "@eui/components/eui-button";
import {NgIf} from "@angular/common";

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
export class UserEntitiesComponent {
  private _selectedUser: User;
  get selectedUser(): User {
    return this._selectedUser;
  }
  @Input() set selectedUser(user: User) {
    this._selectedUser = user;
    this.entities = user?.entities || [];
  }
  @Input() availableEntities: UserEntity[];
  entities: UserEntity[] = [];

  protected addEntityToUser() {

  }

  protected removeEntityFromUser() {

  }
}
