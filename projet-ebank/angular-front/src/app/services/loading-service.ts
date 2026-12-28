import { Service, signal } from '@angular/core';

@Service()
export class LoadingService {
  private loading = signal<boolean>(false);
  isLoading = this.loading.asReadonly();

  setLoading(value: boolean) {
    this.loading.set(value);
  }
}
