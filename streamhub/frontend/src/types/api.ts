// Re-export generated types from schemas
export * from './generated';

import { StreamingSession } from './generated';

export interface PlayRequest {
  session: StreamingSession;
}

export interface PlayResponse {
  sessionId: string;
  status: string;
  session: StreamingSession;
}

export interface Provider {
  id: string;
  name: string;
  color: string;
}

export interface Content {
  contentId: string;
  title: string;
  provider: string;
}
