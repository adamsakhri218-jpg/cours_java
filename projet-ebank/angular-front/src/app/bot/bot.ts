import { AsyncPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MarkdownComponent } from 'ngx-markdown';
import { LoadingService } from '../services/loading-service';
import { HttpClient, HttpDownloadProgressEvent, HttpEventType } from '@angular/common/http';
import { filter, map, Observable } from 'rxjs';

@Component({
  imports: [FormsModule, AsyncPipe, MarkdownComponent],
  selector: 'app-bot',
  styleUrl: './bot.css',
  templateUrl: './bot.html',
})
export class Bot {
  private http = inject(HttpClient);
  loadingService = inject(LoadingService);
  query = '';
  response$?: Observable<string>;

  askAgent() {
    this.response$ = this.http.get('http://localhost:9999/ebank-bot/chat', {
      params: { query: this.query },
      responseType: 'text',
    });
  }
  askAgentStream() {
    this.response$ = this.http
      .get('http://localhost:9999/ebank-bot/chat/stream', {
        params: { query: this.query },
        responseType: 'text',
        observe: 'events',
        reportProgress: true,
      })
      .pipe(
        map((event) => {
          switch (event.type) {
            case HttpEventType.DownloadProgress:
              // le texte recu jusqu'a maintenant
              return (event as HttpDownloadProgressEvent).partialText ?? '';
            case HttpEventType.Response:
              // la reponse complete
              return event.body ?? '';
            default:
              return '';
          }
        }),
        filter((text) => text !== '')
      );
  }
}
