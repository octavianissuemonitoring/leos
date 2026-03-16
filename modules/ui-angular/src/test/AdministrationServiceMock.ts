import {AdministrationService} from "@/shared/services/administration.service";

export interface AdministrationServiceMock extends jasmine.SpyObj<AdministrationService> {}

export function createAdminServiceMock(): AdministrationServiceMock {
  return jasmine.createSpyObj<AdministrationService>('AdministrationService', [
    'searchUsers',
    'getEntityUsers',
    'createUser',
    'updateUser',
    'getUserEntities',
    'deleteUser',
    'deleteEntity',
    'addEntity',
    'updateEntity'
  ]);
}
