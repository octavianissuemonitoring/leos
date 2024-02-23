import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { SharedModule } from '@/shared/shared.module';

import { LandingPageCardComponent } from './components/activity-card/landing-page-card.component';
import { LandingPageComponent } from './containers/landing-page/landing-page.component';
import { LandingPageRoutingModule } from './landing-page-routing.module';

@NgModule({
  imports: [
    SharedModule,
    ReactiveFormsModule,
    LandingPageRoutingModule,
    CommonModule,
  ],
  declarations: [LandingPageCardComponent, LandingPageComponent],
})
export class LandingPageModule {}
