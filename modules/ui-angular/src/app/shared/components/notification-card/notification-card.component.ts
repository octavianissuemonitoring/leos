import { Component, Input, OnInit } from '@angular/core';

import { Notification } from '@/shared/models/notification.model';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';

@Component({
  selector: 'app-notification-card',
  templateUrl: './notification-card.component.html',
  styleUrls: ['./notification-card.component.scss'],
})
export class NotificationCardComponent implements OnInit {
  @Input() notification: Notification;
  sanitizedContent: SafeHtml;

  constructor(private sanitizer: DomSanitizer) { }

  ngOnInit() {
    if (this.notification.body) {
      this.sanitizedContent = this.sanitizer.bypassSecurityTrustHtml(this.decodeHtmlEntities(this.notification.body));
    }
  }

  decodeHtmlEntities(html: string): string {
    const textarea = document.createElement('textarea');
    textarea.innerHTML = html;
    return textarea.value;
  }
}
