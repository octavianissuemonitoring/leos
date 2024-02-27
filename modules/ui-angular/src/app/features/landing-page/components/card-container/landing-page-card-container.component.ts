import { Component, Input, OnInit } from '@angular/core';

@Component({
  selector: 'app-landing-page-card-container',
  templateUrl: './landing-page-card-container.component.html',
  styleUrls: ['./landing-page-card-container.component.scss'],
})
export class LandingPageCardContainerComponent implements OnInit {
  @Input() iconClass: String;
  @Input() labelKey: string;

  proposals = [
    {
      title: 'Proposal test',
      updatedOn: '12/04/2023 12:45',
      updatedBy: 'User1',
    },
    {
      title: 'Proposal test for a long title...',
      updatedOn: '10/12/2023 10:20',
      updatedBy: 'Demo',
    },
    {
      title: 'Another Proposal test',
      updatedOn: '05/11/2024 11:50',
      updatedBy: 'Jane',
    },
  ];
  constructor() {}

  ngOnInit() {}
}
