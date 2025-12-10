import { Component } from '@angular/core';

@Component({
  selector: 'app-entities-manager',
  templateUrl: './entities-manager.component.html',
  styleUrl: './entities-manager.component.scss'
})
export class EntitiesManagerComponent {
  protected entities=  [{name: "Entity 1"}, {name: "Entity 2"}];

  constructor() {
  }

  protected search($event: string) {

  }
}
