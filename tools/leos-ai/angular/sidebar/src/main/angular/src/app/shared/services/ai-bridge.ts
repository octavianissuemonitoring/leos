import { Injectable, OnDestroy, inject } from '@angular/core';
import { Subject, Observable, BehaviorSubject, Subscription } from 'rxjs';
import {Message} from "@shared/models/messages.models";
import {DocInfo} from "@shared/models/document.model";
import {StoreService} from "@shared/services/store.service";

@Injectable({ providedIn: 'root' })
export class AIBridgeService implements OnDestroy {
  private store = inject(StoreService);

  private messageSubject = new Subject<Message>();
  private docInfoBS = new BehaviorSubject<DocInfo>(null);
  docInfo$: Observable<DocInfo>;

  private subs: Subscription;

  constructor() {
    this.docInfo$ = this.docInfoBS.asObservable();
    if (window.location && window.location.ancestorOrigins && window.location.ancestorOrigins.length > 0) {
      this.subs = this.listenForMessages(window.location.ancestorOrigins[0]).subscribe(message => {
        console.log('Received message from parent:', message);
        if (message.type === 'responseDocument') {
          const data = message.data as DocInfo;
          this.docInfoBS.next(data);
        }
        if (message.type === 'config') {
          this.store.setConfig(message.data);
        }
      });
    }
  }

  ngOnDestroy(): void {
     if (this.subs) {
       this.subs.unsubscribe();
     }
  }

  listenForMessages(allowedOrigin: string): Observable<Message> {
    window.addEventListener('message', (event: MessageEvent<Message>) => {
      if (event.origin !== allowedOrigin) return;
      this.messageSubject.next(event.data);
    });

    return this.messageSubject.asObservable();
  }

  sendMessageToParent(message: unknown, targetOrigin = '*') {
    window.parent.postMessage(message, targetOrigin);
  }

  requestDocInfo() {
    this.sendMessage({type: 'requestDocument', data: ''});
  }

  requestConfig() {
    this.sendMessage({type: 'getConfig', data: ''});
  }

  sendMessage(message: unknown) {
    if (window.location && window.location.ancestorOrigins && window.location.ancestorOrigins.length > 0) {
      this.sendMessageToParent(message, window.location.ancestorOrigins[0]);
    }
  }
}
