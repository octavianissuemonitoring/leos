import {AppConfigService} from "@/core/services/app-config.service";


export interface AppConfigMock extends jasmine.SpyObj<AppConfigService> {}

export function createAppConfigMock(): AppConfigMock {
  return jasmine.createSpyObj<AppConfigService>('AppConfigService', [
    'config'
  ]);
}
