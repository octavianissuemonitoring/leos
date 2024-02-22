import { Component, Input, OnInit } from '@angular/core';

@Component({
  selector: 'app-ladning-page-card',
  templateUrl: './ladning-page-card.component.html',
  styleUrls: ['./ladning-page-card.component.scss'],
})
export class LandingPageCard implements OnInit {
  @Input() iconClass: string = '';
  @Input() labelKey: string = '';
  constructor() {}

  ngOnInit() {}
}
