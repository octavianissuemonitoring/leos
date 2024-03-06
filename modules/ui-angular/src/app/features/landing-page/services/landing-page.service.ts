import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { apiBaseUrl } from 'src/config';
import { HttpClient, HttpHeaders, HttpResponse } from '@angular/common/http';
import { PackagesRecentlyChanged } from '@/shared/models/package-recently-changed.model';

@Injectable({
  providedIn: 'root',
})
export class LandingPageService {
  constructor(private http: HttpClient) {}

  findRecentPackagesForUser(
    userName: string,
    numberOfRecentPackages: number,
  ): Observable<PackagesRecentlyChanged[]> {
    return this.http.get<PackagesRecentlyChanged[]>(
      `${apiBaseUrl}/package/find-recent-packages-by-user/${userName}/${numberOfRecentPackages}`,
    );
  }
}
