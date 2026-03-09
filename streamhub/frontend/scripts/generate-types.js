const fs = require('fs');
const path = require('path');

const SCHEMAS_DIR = path.join(__dirname, '../../src/main/resources/schemas/providers');
const OUTPUT_FILE = path.join(__dirname, '../src/types/generated.ts');

function toLabel(fieldName) {
  return fieldName.replace(/([A-Z])/g, ' $1').replace(/^./, s => s.toUpperCase()).trim();
}

function readAllSchemas() {
  const files = fs.readdirSync(SCHEMAS_DIR).filter(f => f.endsWith('.json'));
  return files.map(file => {
    const schema = JSON.parse(fs.readFileSync(path.join(SCHEMAS_DIR, file), 'utf8'));
    const providerType = schema.properties?.providerType?.default;
    const interfaceName = schema.javaType?.split('.').pop() || file.replace('.json', '');
    return { file, schema, providerType, interfaceName };
  });
}

function extractEnums(schemas) {
  const enums = new Map();

  for (const { schema } of schemas) {
    for (const [field, def] of Object.entries(schema.properties || {})) {
      if (def.enum && def.javaType) {
        const enumName = def.javaType.split('.').pop();
        if (!enums.has(enumName)) {
          const titles = def.enumTitles || def.enum;
          const labels = {};
          def.enum.forEach((v, i) => { labels[v] = titles[i] || v; });
          enums.set(enumName, {
            name: enumName,
            values: def.enum,
            labels,
            defaultValue: def.default
          });
        }
      }
    }
  }

  return enums;
}

function generateEnumType(enumName, values, labels, defaultValue) {
  const unionType = values.map(v => `'${v}'`).join(' | ');
  const arrayValues = values.map(v => `'${v}'`).join(', ');
  const selectableValues = values.filter(v => v !== defaultValue);
  const selectableArrayValues = selectableValues.map(v => `'${v}'`).join(', ');
  const labelEntries = values.map(v => `  '${v}': '${labels[v]}'`).join(',\n');

  return `export type ${enumName} = ${unionType};

const ${enumName.toUpperCase()}_LABELS: Record<${enumName}, string> = {
${labelEntries}
};`;
}

function generateEnumConfig(enums) {
  if (enums.size === 0) {
    return `export const ENUM_CONFIG: Record<string, { values: readonly string[]; selectable: readonly string[]; labels: Record<string, string> }> = {};

export const getEnumSelectable = (enumType: string): readonly string[] => [];

export const getEnumLabel = (enumType: string, value: string): string => value;`;
  }

  const entries = Array.from(enums.values()).map(e => {
    const selectable = e.values.filter(v => v !== e.defaultValue).map(v => `'${v}'`).join(', ');
    const labels = e.values.map(v => `    '${v}': '${e.labels[v]}'`).join(',\n');
    return `  '${e.name}': {
    values: [${e.values.map(v => `'${v}'`).join(', ')}] as const,
    selectable: [${selectable}] as const,
    labels: {
${labels}
    } as Record<string, string>
  }`;
  });

  return `export const ENUM_CONFIG = {
${entries.join(',\n')}
} as const;

export const getEnumSelectable = (enumType: string): readonly string[] =>
  ENUM_CONFIG[enumType as keyof typeof ENUM_CONFIG]?.selectable ?? [];

export const getEnumLabel = (enumType: string, value: string): string =>
  ENUM_CONFIG[enumType as keyof typeof ENUM_CONFIG]?.labels[value] ?? value;`;
}

function generateInterface(schema, interfaceName, providerType) {
  const props = [];
  const required = schema.required || [];

  for (const [field, def] of Object.entries(schema.properties || {})) {
    const optional = !required.includes(field) ? '?' : '';
    let type;

    if (field === 'providerType') {
      type = `'${providerType}'`;
    } else if (def.enum && def.javaType) {
      type = def.javaType.split('.').pop();
    } else if (def.enum) {
      type = def.enum.map(v => `'${v}'`).join(' | ');
    } else {
      type = 'string';
    }

    props.push(`  ${field}${optional}: ${type};`);
  }

  return `export interface ${interfaceName} {\n${props.join('\n')}\n}`;
}

function generateFieldsConfig(schemas) {
  const allFields = new Map();

  for (const { schema, providerType } of schemas) {
    for (const [field, def] of Object.entries(schema.properties || {})) {
      if (!allFields.has(field)) {
        const enumType = def.javaType?.split('.').pop();
        const label = def.title || toLabel(field);
        allFields.set(field, {
          name: field,
          label,
          isEnum: !!def.enum,
          enumType: def.enum ? enumType : undefined,
          providers: []
        });
      }
      allFields.get(field).providers.push(providerType);
    }
  }

  const entries = Array.from(allFields.values()).map(f => {
    const providers = f.providers.map(p => `'${p}'`).join(', ');
    return `  ${f.name}: {
    label: '${f.label}',
    isEnum: ${f.isEnum},
    enumType: ${f.enumType ? `'${f.enumType}'` : 'undefined'},
    providers: [${providers}] as const
  }`;
  });

  return `export const SESSION_FIELDS = {
${entries.join(',\n')}
} as const;

export type SessionFieldName = keyof typeof SESSION_FIELDS;

export const getFieldsForProvider = (providerType: ProviderType): SessionFieldName[] =>
  (Object.keys(SESSION_FIELDS) as SessionFieldName[]).filter(
    field => SESSION_FIELDS[field].providers.includes(providerType as never)
  );`;
}

function generateProviderConfig(schemas) {
  const configs = schemas.map(({ providerType, interfaceName, schema }) => {
    const fields = Object.keys(schema.properties || {}).filter(f => f !== 'providerType');
    const fieldsStr = fields.map(f => `'${f}'`).join(', ');
    const hasQuality = 'quality' in (schema.properties || {});
    const qualityDefault = schema.properties?.quality?.default;
    return `  '${providerType}': {
    interfaceName: '${interfaceName}',
    fields: [${fieldsStr}] as const,
    hasQuality: ${hasQuality},
    qualityDefault: ${qualityDefault ? `'${qualityDefault}'` : 'undefined'}
  }`;
  });

  return `export const PROVIDER_CONFIG = {
${configs.join(',\n')}
} as const;

export type ProviderType = keyof typeof PROVIDER_CONFIG;
export const PROVIDER_TYPES = Object.keys(PROVIDER_CONFIG) as ProviderType[];`;
}

function generateSessionFactory() {
  return `export function createSession(
  providerType: ProviderType,
  params: Record<string, string | undefined>
): StreamingSession {
  const config = PROVIDER_CONFIG[providerType];
  const session: Record<string, unknown> = { providerType };

  for (const field of config.fields) {
    if (params[field] !== undefined) {
      session[field] = params[field];
    }
  }

  return session as unknown as StreamingSession;
}`;
}

function generateFormatters() {
  return `export const formatFieldValue = (field: SessionFieldName, value: unknown): string => {
  if (value === undefined || value === null) return '';
  const config = SESSION_FIELDS[field];
  if (config.isEnum && config.enumType) {
    return getEnumLabel(config.enumType, value as string);
  }
  return String(value);
};

export const getSessionFieldValue = (session: StreamingSession, field: SessionFieldName): unknown =>
  (session as unknown as Record<string, unknown>)[field];`;
}

function generateTypes() {
  console.log('Generating TypeScript types from JSON schemas...\n');

  const schemas = readAllSchemas();
  const enums = extractEnums(schemas);

  const enumTypes = Array.from(enums.values())
    .map(e => generateEnumType(e.name, e.values, e.labels, e.defaultValue))
    .join('\n\n');

  const interfaces = schemas
    .map(({ schema, interfaceName, providerType }) =>
      generateInterface(schema, interfaceName, providerType))
    .join('\n\n');

  const unionType = schemas.map(s => s.interfaceName).join(' | ');

  const output = `// Auto-generated from JSON schemas - DO NOT EDIT
// Run 'npm run generate-types' to regenerate
// Source: src/main/resources/schemas/providers/

${enumTypes}

${generateEnumConfig(enums)}

${interfaces}

export type StreamingSession = ${unionType};

${generateProviderConfig(schemas)}

${generateFieldsConfig(schemas)}

${generateSessionFactory()}

${generateFormatters()}
`;

  fs.mkdirSync(path.dirname(OUTPUT_FILE), { recursive: true });
  fs.writeFileSync(OUTPUT_FILE, output);

  console.log('Generated from schemas:');
  schemas.forEach(({ file, interfaceName }) => {
    console.log(`  ${file} → ${interfaceName}`);
  });
  console.log(`\nEnums: ${Array.from(enums.keys()).join(', ')}`);
  console.log(`\nOutput: ${OUTPUT_FILE}`);
}

generateTypes();
