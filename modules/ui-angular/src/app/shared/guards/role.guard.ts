import {CanActivateFn} from '@angular/router';
import {Store} from '@ngrx/store';
import {getUserState, UserState} from '@eui/core';
import {map} from 'rxjs';
import {inject} from '@angular/core';

export const roleGuard: CanActivateFn = (route, state) => {
  const store = inject(Store);

  return store.select(getUserState).pipe(
    map((userState: UserState) => {
      const requiredRoles = route.data['roles'] || [];
      return requiredRoles.some(r => userState.roles.includes(r));
    })
  );
};
