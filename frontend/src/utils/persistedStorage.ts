const STORAGE_PREFIX = "bettercanoas:";

export interface PersistedEnvelope<T> {
  version: number;
  data: T;
}

export interface PersistedOptions<T> {
  version: number;
  defaultValue: T;
  validate?: (value: unknown) => value is T;
  migrate?: (oldData: unknown, oldVersion: number) => T | null;
}

function getStorageKey(key: string): string {
  return key.startsWith(STORAGE_PREFIX) ? key : `${STORAGE_PREFIX}${key}`;
}

function isEnvelope(value: unknown): value is PersistedEnvelope<unknown> {
  return (
    typeof value === "object" &&
    value !== null &&
    "version" in value &&
    typeof (value as { version: unknown }).version === "number" &&
    Number.isInteger((value as { version: unknown }).version) &&
    "data" in value
  );
}

export function readPersistedValue<T>(
  key: string,
  options: PersistedOptions<T>
): T {
  const storageKey = getStorageKey(key);

  try {
    const raw = window.localStorage.getItem(storageKey);
    if (raw === null) {
      return options.defaultValue;
    }

    const parsed: unknown = JSON.parse(raw);
    if (!isEnvelope(parsed)) {
      window.localStorage.removeItem(storageKey);
      return options.defaultValue;
    }

    if (parsed.version === options.version) {
      if (!options.validate || options.validate(parsed.data)) {
        return parsed.data as T;
      }
      window.localStorage.removeItem(storageKey);
      return options.defaultValue;
    }

    if (options.migrate) {
      const migrated = options.migrate(parsed.data, parsed.version);
      if (
        migrated !== null &&
        (!options.validate || options.validate(migrated))
      ) {
        writePersistedValue(key, options.version, migrated);
        return migrated;
      }
    }

    window.localStorage.removeItem(storageKey);
    return options.defaultValue;
  } catch {
    try {
      window.localStorage.removeItem(storageKey);
    } catch {
      // Ignora erros de acesso ao storage (modo privado / restrições)
    }
    return options.defaultValue;
  }
}

export function writePersistedValue<T>(
  key: string,
  version: number,
  data: T
): void {
  const storageKey = getStorageKey(key);
  try {
    const envelope: PersistedEnvelope<T> = { version, data };
    window.localStorage.setItem(storageKey, JSON.stringify(envelope));
  } catch {
    // Ignora falhas de cota ou bloqueio de storage
  }
}

export function removePersistedValue(key: string): void {
  const storageKey = getStorageKey(key);
  try {
    window.localStorage.removeItem(storageKey);
  } catch {
    // Ignora falhas de acesso ao storage
  }
}

export function cleanupLegacyStorage(keys: readonly string[]): void {
  try {
    for (const key of keys) {
      window.localStorage.removeItem(key);
    }
  } catch {
    // Ignora falhas de acesso ao storage
  }
}
