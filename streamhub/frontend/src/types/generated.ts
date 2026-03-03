// Auto-generated from JSON schemas - DO NOT EDIT
// Run 'npm run generate-types' to regenerate
// Source: src/main/resources/schemas/providers/

export type VideoQuality = 'SD' | 'HD' | 'FULL_HD' | 'UHD_4K' | 'AUTO';

const VIDEOQUALITY_LABELS: Record<VideoQuality, string> = {
  'SD': 'SD',
  'HD': 'HD',
  'FULL_HD': 'Full HD',
  'UHD_4K': '4K UHD',
  'AUTO': 'Auto'
};

export const ENUM_CONFIG = {
  'VideoQuality': {
    values: ['SD', 'HD', 'FULL_HD', 'UHD_4K', 'AUTO'] as const,
    selectable: ['SD', 'HD', 'FULL_HD', 'UHD_4K'] as const,
    labels: {
    'SD': 'SD',
    'HD': 'HD',
    'FULL_HD': 'Full HD',
    'UHD_4K': '4K UHD',
    'AUTO': 'Auto'
    } as Record<string, string>
  }
} as const;

export const getEnumSelectable = (enumType: string): readonly string[] =>
  ENUM_CONFIG[enumType as keyof typeof ENUM_CONFIG]?.selectable ?? [];

export const getEnumLabel = (enumType: string, value: string): string =>
  ENUM_CONFIG[enumType as keyof typeof ENUM_CONFIG]?.labels[value] ?? value;

export interface AmazonSession {
  providerType?: 'amazon';
  contentId: string;
  title: string;
  userId: string;
}

export interface HBOSession {
  providerType?: 'hbo';
  contentId: string;
  title: string;
  userId: string;
}

export interface NetflixSession {
  providerType?: 'netflix';
  contentId: string;
  title: string;
  userId: string;
  quality?: VideoQuality;
}

export type StreamingSession = AmazonSession | HBOSession | NetflixSession;

export const PROVIDER_CONFIG = {
  'amazon': {
    interfaceName: 'AmazonSession',
    fields: ['contentId', 'title', 'userId'] as const,
    hasQuality: false,
    qualityDefault: undefined
  },
  'hbo': {
    interfaceName: 'HBOSession',
    fields: ['contentId', 'title', 'userId'] as const,
    hasQuality: false,
    qualityDefault: undefined
  },
  'netflix': {
    interfaceName: 'NetflixSession',
    fields: ['contentId', 'title', 'userId', 'quality'] as const,
    hasQuality: true,
    qualityDefault: 'AUTO'
  }
} as const;

export type ProviderType = keyof typeof PROVIDER_CONFIG;
export const PROVIDER_TYPES = Object.keys(PROVIDER_CONFIG) as ProviderType[];

export const SESSION_FIELDS = {
  providerType: {
    label: 'Provider',
    isEnum: false,
    enumType: undefined,
    providers: ['amazon', 'hbo', 'netflix'] as const
  },
  contentId: {
    label: 'Content ID',
    isEnum: false,
    enumType: undefined,
    providers: ['amazon', 'hbo', 'netflix'] as const
  },
  title: {
    label: 'Title',
    isEnum: false,
    enumType: undefined,
    providers: ['amazon', 'hbo', 'netflix'] as const
  },
  userId: {
    label: 'User',
    isEnum: false,
    enumType: undefined,
    providers: ['amazon', 'hbo', 'netflix'] as const
  },
  quality: {
    label: 'Quality',
    isEnum: true,
    enumType: 'VideoQuality',
    providers: ['netflix'] as const
  }
} as const;

export type SessionFieldName = keyof typeof SESSION_FIELDS;

export const getFieldsForProvider = (providerType: ProviderType): SessionFieldName[] =>
  (Object.keys(SESSION_FIELDS) as SessionFieldName[]).filter(
    field => SESSION_FIELDS[field].providers.includes(providerType as never)
  );

export function createSession(
  providerType: ProviderType,
  params: Record<string, string | undefined>
): StreamingSession {
  const config = PROVIDER_CONFIG[providerType];
  const session: Record<string, unknown> = { providerType };

  for (const field of config.fields) {
    if (field === 'quality' && config.hasQuality) {
      session[field] = params[field] ?? config.qualityDefault;
    } else if (params[field] !== undefined) {
      session[field] = params[field];
    }
  }

  return session as unknown as StreamingSession;
}

export const formatFieldValue = (field: SessionFieldName, value: unknown): string => {
  if (value === undefined || value === null) return '';
  const config = SESSION_FIELDS[field];
  if (config.isEnum && config.enumType) {
    return getEnumLabel(config.enumType, value as string);
  }
  return String(value);
};

export const getSessionFieldValue = (session: StreamingSession, field: SessionFieldName): unknown =>
  (session as unknown as Record<string, unknown>)[field];
