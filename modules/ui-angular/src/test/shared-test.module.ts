import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import {AdministrationService} from "@/shared/services/administration.service";
import {createAdminServiceMock} from "./AdministrationServiceMock";
import {LeosDialogService} from "@/shared/services/leos-dialog.service";
import {AppConfigService} from "@/core/services/app-config.service";
import {Subject} from "rxjs";
import {createLeosDialogServiceMock} from "./LeosDialogServiceMock";
import {createAppConfigMock} from "./AppConfigMock";



@NgModule({
  declarations: [],
  imports: [
    CommonModule
  ],
  providers: [
    { provide: AdministrationService, useFactory: createAdminServiceMock },
    { provide: LeosDialogService, useFactory: createLeosDialogServiceMock},
    { provide: AppConfigService, useFactory: createAppConfigMock },
  ]
})
export class SharedTestModule { }
