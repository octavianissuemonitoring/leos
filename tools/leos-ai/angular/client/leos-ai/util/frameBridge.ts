import {Observable, Subject} from "rxjs";
import {Message} from "../leos-ai";
import {ILeosAIJsonConfig} from "../../../shared/models/config.model";

export class FrameBridge {
    iFrame: HTMLIFrameElement | undefined;
    private messageSubject = new Subject<Message>();

    sendMessage(message: unknown, targetOrigin = '*', config: ILeosAIJsonConfig) {
        if (config.sidebarContainer != null) {
            this.iFrame = document.getElementById(config.sidebarContainer) as HTMLIFrameElement;
        }
        if (!this.iFrame) {
            console.error('Iframe not initialised');
            return;
        }
        this.iFrame.contentWindow?.postMessage(message, targetOrigin);
    }

    listenForMessages(allowedOrigin: string): Observable<Message> {
        window.addEventListener('message', (event: MessageEvent<Message>) => {
            if (event.origin !== allowedOrigin) return;
            this.messageSubject.next(event.data);
        });

        return this.messageSubject.asObservable();
    }

}