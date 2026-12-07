import { useCallback, useState } from "react";
import {
  readPersistedValue,
  writePersistedValue,
  type PersistedOptions,
} from "../utils/persistedStorage";

export function usePersistedState<T>(
  key: string,
  options: PersistedOptions<T>
): [T, (value: T | ((prev: T) => T)) => void] {
  const [state, setState] = useState<T>(() =>
    readPersistedValue(key, options)
  );

  const setPersistedState = useCallback(
    (value: T | ((prev: T) => T)) => {
      setState((prev) => {
        const next =
          typeof value === "function"
            ? (value as (prev: T) => T)(prev)
            : value;
        writePersistedValue(key, options.version, next);
        return next;
      });
    },
    [key, options.version]
  );

  return [state, setPersistedState];
}
