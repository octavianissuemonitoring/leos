import { Injectable, OnDestroy } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { Classification } from "../../../../../../../../shared/models/classifications.models";

@Injectable({providedIn: 'root'})
export class EventsService implements OnDestroy {
    private selectEventBS =  new BehaviorSubject<Classification>(null);
    private changeEventBS =  new BehaviorSubject<Classification>(null);
    private hoverEventBS =  new BehaviorSubject<Classification>(null);
    public selectEvent$ : Observable<Classification>;
    public changeEvent$ : Observable<Classification>;
    public hoverEvent$ : Observable<Classification>;

    constructor() {
        this.hoverEvent$ = this.hoverEventBS.asObservable();
        this.selectEvent$ = this.selectEventBS.asObservable();
        this.changeEvent$ = this.changeEventBS.asObservable();
    }

    select(c: Classification) {
        this.selectEventBS.next(c);
    }

    changeSize(c: Classification) {
        this.changeEventBS.next(c);
    }

    hover(c: Classification) {
        this.hoverEventBS.next(c);
    }

    ngOnDestroy(): void {
        this.selectEventBS.complete();
        this.hoverEventBS.complete();
    }
}
