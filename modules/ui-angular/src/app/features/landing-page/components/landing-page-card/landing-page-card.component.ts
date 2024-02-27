import { Component, Input, OnInit } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-landing-page-card',
  templateUrl: './landing-page-card.component.html',
  styleUrls: ['./landing-page-card.component.css'],
})
export class LandingPageCardComponent implements OnInit {
  @Input() proposal: any;
  constructor(translateService: TranslateService) {}

  ngOnInit() {}
}
