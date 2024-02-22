import { NgModule } from '@angular/core';
import { LandingPageComponent } from './containers/landing-page/landing-page.component';
import { SharedModule } from '@/shared/shared.module';
import { ReactiveFormsModule } from '@angular/forms';
import { LandingPageRoutingModule } from './landing-page-routing.module';
import { CommonModule } from '@angular/common';
import { LandingPageCard } from './components/activity-card/ladning-page-card.component';

@NgModule({
  imports: [
    SharedModule,
    ReactiveFormsModule,
    LandingPageRoutingModule,
    CommonModule,
  ],
  declarations: [LandingPageComponent, LandingPageCard],
})
export class LandingPageModule {}
