import { CanActivateFn } from '@angular/router';
import {filter, map, of, switchMap} from "rxjs";
import {AppConfigService} from "@/core/services/app-config.service";

export const roleGuard: CanActivateFn = (route, state) => {
  // TODO
  return true;
};
