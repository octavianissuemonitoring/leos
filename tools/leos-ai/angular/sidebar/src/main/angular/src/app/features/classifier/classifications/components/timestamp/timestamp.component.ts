'use strict';

import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';

@Component({
  selector: 'app-timestamp',
  templateUrl: './timestamp.component.html'
})
export class TimestampComponent implements OnChanges {
  // A fuzzy, relative (eg. '6 days ago') format of the timestamp.
  public relativeTimestamp: string;

  // A formatted version of the timestamp (eg. 'Tue 22nd Dec 2015, 16:00')
  public absoluteTimestamp : string;

  //Bindings
  @Input()
  public className?: string;

  @Input()
  public href?: string;

  @Input()
  public timestamp?: Date;

  constructor() {
    this.relativeTimestamp = '';
    this.absoluteTimestamp = '';
  }

  format(date: Date): string {
    return date.toDateString() + ' ' + date.toLocaleTimeString();
  }

  updateTimestamp() {
    this.absoluteTimestamp = this.format(new Date(this.timestamp as Date));
  }

  public ngOnChanges (changes: SimpleChanges): void {
    if (!changes['timestamp']) return;
    this.updateTimestamp();
  };
}
