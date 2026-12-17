export type ApplicationStatus = 'PENDING' | 'APPROVED' | 'REJECTED';
export type DecisionType = 'APPROVE' | 'REJECT';

export interface CreateApplicationRequest {
  title: string;
  description: string;
  amount: number;
  currency: string;
  costCenterId: string;
}

export interface SubmitDecisionRequest {
  decisionType: DecisionType;
  comment?: string;
}

export interface ApplicationResponse {
  id: string;
  title: string;
  description: string;
  amount: number;
  currency: string;
  amountEur: number;
  status: ApplicationStatus;
  requiredApprovals: number;
  requesterId: string;
  costCenter: string;
  category: string;
  createdAt: string;
  updatedAt: string;
}

export interface DecisionResponse {
  id: string;
  decisionType: DecisionType;
  comment: string | null;
  approverId: string;
  createdAt: string;
}

export interface ApplicationDetailsResponse extends ApplicationResponse {
  decisions: DecisionResponse[];
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}
