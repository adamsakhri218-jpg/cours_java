import { AsyncPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { catchError, map, Observable, of } from 'rxjs';
import { Account, AccountListState, RequestStatus } from '../model/account.model';
import { LoadingService } from '../services/loading-service';

@Component({
  imports: [AsyncPipe],
  selector: 'app-accounts',
  styleUrl: './accounts.css',
  templateUrl: './accounts.html',
})
export class Accounts {
  private http = inject(HttpClient);
  loadingService = inject(LoadingService);
  requestStatus = RequestStatus;

  accounts$: Observable<AccountListState> = this.http
    .get<Account[]>('http://localhost:9999/ebank-service/accounts')
    .pipe(
      map((accounts) => ({ accounts, status: RequestStatus.SUCCESS })),
      catchError((error: HttpErrorResponse) =>
        of({ status: RequestStatus.ERROR, errorMessage: error.message })
      )
    );
}
