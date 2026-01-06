import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {User, Entity} from "@/shared";
import {apiBaseUrl} from "../../../config";

@Injectable()
export class AdministrationService {

  constructor(private httpClient: HttpClient) { }

  getUserEntities() {
    return this.httpClient.get<Entity[]>(
      `${apiBaseUrl}/secured/administration/entities`,
    );
  }

  getEntityUsers(entityId: string) {
    return this.httpClient.get<User[]>(
      `${apiBaseUrl}/secured/administration/entities/${entityId}/users`,
    );
  }

  addEntity(entity: Entity) {
    return this.httpClient.post(
      `${apiBaseUrl}/secured/administration/entities`,
      entity,
    );
  }
}
