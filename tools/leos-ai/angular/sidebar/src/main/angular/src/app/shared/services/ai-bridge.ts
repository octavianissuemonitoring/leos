import { Injectable } from '@angular/core';
import { Subject, Observable } from 'rxjs';
import {Message} from "@shared/models/messages.models";

@Injectable({ providedIn: 'root' })
export class AIBridgeService {
  private messageSubject = new Subject<Message>();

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
}
