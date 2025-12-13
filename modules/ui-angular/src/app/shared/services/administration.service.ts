import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {User, UserEntity} from "@/shared";
import {apiBaseUrl} from "../../../config";

@Injectable()
export class AdministrationService {

  constructor(private httpClient: HttpClient) { }

  getUserEntities() {
    return this.httpClient.get<UserEntity[]>(
      `${apiBaseUrl}/secured/administration/entities`,
    );
  }

  getEntityUsers(entityId: string) {
    return this.httpClient.get<User[]>(
      `${apiBaseUrl}/secured/administration//entities/${entityId}/users`,
    );
  }
}
