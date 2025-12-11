import {Component, OnInit} from '@angular/core';
import {AdministrationService} from "@/shared/services/administration.service";
import {UserEntity} from "@/shared";

@Component({
  selector: 'app-entities-manager',
  templateUrl: './entities-manager.component.html',
  styleUrl: './entities-manager.component.scss',
  providers: [AdministrationService]
})
export class EntitiesManagerComponent implements OnInit {
  protected entities: UserEntity[] =  [];

  constructor(private adminService: AdministrationService) {
  }

  ngOnInit(): void {
      this.adminService.getUserEntities().subscribe(entities => this.entities = entities);
  }

  protected search($event: string) {

  }
}
