export interface Account {
  id: string;
  balance: number;
  createdAt: string;
  type: string;
  customerId: number;
}

export enum RequestStatus {
  SUCCESS,
  ERROR,
}

// Etat de la requete : soit la liste des comptes, soit un message d'erreur
export interface AccountListState {
  accounts?: Account[];
  status: RequestStatus;
  errorMessage?: string;
}
