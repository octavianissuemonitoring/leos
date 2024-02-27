import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { SharedModule } from '@/shared/shared.module';

import { LandingPageCardContainerComponent } from './components/card-container/landing-page-card-container.component';
import { LandingPageComponent } from './containers/landing-page/landing-page.component';
import { LandingPageCardComponent } from './components/landing-page-card/landing-page-card.component';
import { LandingPageRoutingModule } from './landing-page-routing.module';

@NgModule({
  imports: [
    SharedModule,
    ReactiveFormsModule,
    LandingPageRoutingModule,
    CommonModule,
  ],
  declarations: [
    LandingPageCardContainerComponent,
    LandingPageComponent,
    LandingPageCardComponent,
  ],
})
export class LandingPageModule {}
