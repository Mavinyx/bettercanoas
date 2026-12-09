import {
  useId,
  useMemo,
  useRef,
  useState,
  type KeyboardEvent,
  type ReactNode,
} from "react";

export interface AutocompleteOption {
  value: string;
  label: string;
  hint?: string;
}

interface AutocompleteFieldProps {
  id: string;
  label: string;
  placeholder: string;
  allLabel: string;
  value: string;
  options: AutocompleteOption[];
  filterOptions: (query: string) => AutocompleteOption[];
  onChange: (value: string) => void;
  renderEmpty?: (query: string) => ReactNode;
}

export default function AutocompleteField({
  id,
  label,
  placeholder,
  allLabel,
  value,
  options,
  filterOptions,
  onChange,
  renderEmpty,
}: AutocompleteFieldProps) {
  const listboxId = useId();
  const inputRef = useRef<HTMLInputElement | null>(null);

  const [isOpen, setIsOpen] = useState(false);
  const [draftQuery, setDraftQuery] = useState<string | null>(null);
  const [highlightedIndex, setHighlightedIndex] = useState(0);

  const selectedOption = useMemo(
    () => options.find((opt) => opt.value === value) ?? null,
    [options, value]
  );

  const displayValue =
    draftQuery !== null ? draftQuery : (selectedOption?.label ?? "");

  const isFiltering = draftQuery !== null && draftQuery.trim().length > 0;

  const filteredOptions = useMemo(() => {
    if (!isFiltering || draftQuery === null) {
      return options;
    }
    return filterOptions(draftQuery);
  }, [draftQuery, filterOptions, isFiltering, options]);

  function selectOption(nextValue: string) {
    setDraftQuery(null);
    setIsOpen(false);
    setHighlightedIndex(0);
    onChange(nextValue);
  }

  function handleClear() {
    setDraftQuery(null);
    setIsOpen(false);
    setHighlightedIndex(0);
    onChange("");
    inputRef.current?.focus();
  }

  function handleKeyDown(event: KeyboardEvent<HTMLInputElement>) {
    if (event.key === "Escape") {
      setIsOpen(false);
      setDraftQuery(null);
      return;
    }

    if (event.key === "ArrowDown") {
      event.preventDefault();
      if (!isOpen) {
        setIsOpen(true);
        setHighlightedIndex(0);
        return;
      }
      if (filteredOptions.length > 0) {
        setHighlightedIndex((prev) => (prev + 1) % filteredOptions.length);
      }
      return;
    }

    if (event.key === "ArrowUp") {
      event.preventDefault();
      if (!isOpen) {
        setIsOpen(true);
        setHighlightedIndex(Math.max(0, filteredOptions.length - 1));
        return;
      }
      if (filteredOptions.length > 0) {
        setHighlightedIndex(
          (prev) => (prev - 1 + filteredOptions.length) % filteredOptions.length
        );
      }
      return;
    }

    if (event.key === "Enter") {
      if (isOpen && filteredOptions.length > 0) {
        event.preventDefault();
        const target =
          filteredOptions[highlightedIndex] ?? filteredOptions[0];
        if (target) {
          selectOption(target.value);
        }
      }
    }
  }

  const showClear = Boolean(value) || displayValue.length > 0;

  return (
    <div className="relative w-full min-w-0">
      <label
        htmlFor={id}
        className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#6b6257]"
      >
        {label}
      </label>

      <div className="relative flex items-center">
        <input
          ref={inputRef}
          id={id}
          type="text"
          role="combobox"
          autoComplete="off"
          aria-expanded={isOpen}
          aria-controls={listboxId}
          aria-autocomplete="list"
          value={displayValue}
          placeholder={placeholder}
          onFocus={() => {
            setIsOpen(true);
            setHighlightedIndex(0);
          }}
          onBlur={() => {
            setIsOpen(false);
            setDraftQuery(null);
          }}
          onChange={(e) => {
            const next = e.target.value;
            setDraftQuery(next);
            setIsOpen(true);
            setHighlightedIndex(0);
            if (next === "" && value !== "") {
              onChange("");
            }
          }}
          onKeyDown={handleKeyDown}
          className="w-full rounded-xl border border-[#d5cebe] bg-[#f5f1e8] py-2.5 pl-3.5 pr-16 text-sm sm:text-base font-medium text-[#241d18] placeholder:text-[#6b6257] transition-colors hover:bg-[#ede7da] focus:border-[#5e642c] focus:bg-[#faf8f3] focus:outline-none"
        />

        <div className="absolute right-2 flex items-center gap-1">
          {showClear && (
            <button
              type="button"
              tabIndex={-1}
              aria-label={`Limpar ${label}`}
              onMouseDown={(e) => {
                e.preventDefault();
                handleClear();
              }}
              className="flex h-7 w-7 items-center justify-center rounded-lg text-[#6b6257] transition-colors hover:bg-[#ede7da] hover:text-[#241d18] cursor-pointer"
            >
              <i className="fa-solid fa-xmark text-xs" aria-hidden="true" />
            </button>
          )}
          <button
            type="button"
            tabIndex={-1}
            aria-label={`Mostrar opções de ${label}`}
            onMouseDown={(e) => {
              e.preventDefault();
              if (isOpen) {
                setIsOpen(false);
              } else {
                setIsOpen(true);
                inputRef.current?.focus();
              }
            }}
            className="flex h-7 w-7 items-center justify-center rounded-lg text-[#6b6257] transition-colors hover:bg-[#ede7da] hover:text-[#241d18] cursor-pointer"
          >
            <i
              className={`fa-solid fa-chevron-down text-[11px] transition-transform ${
                isOpen ? "rotate-180" : ""
              }`}
              aria-hidden="true"
            />
          </button>
        </div>
      </div>

      {isOpen && (
        <div
          id={listboxId}
          role="listbox"
          className="absolute left-0 right-0 top-full z-[900] mt-1.5 max-h-64 overflow-y-auto rounded-2xl border border-[#d5cebe] bg-[#faf8f3] p-1.5 shadow-lg"
        >
          {!isFiltering && (
            <button
              type="button"
              role="option"
              aria-selected={value === ""}
              onMouseDown={(e) => {
                e.preventDefault();
                selectOption("");
              }}
              className={`flex w-full items-center justify-between rounded-xl px-3 py-2 text-left text-sm transition-colors cursor-pointer ${
                value === ""
                  ? "bg-[#eef2e2] font-semibold text-[#241d18]"
                  : "text-[#6b6257] hover:bg-[#f5f1e8] hover:text-[#241d18]"
              }`}
            >
              <span>{allLabel}</span>
              {value === "" && (
                <i
                  className="fa-solid fa-check text-xs text-[#5e642c]"
                  aria-hidden="true"
                />
              )}
            </button>
          )}

          {filteredOptions.length === 0 ? (
            <div className="px-3 py-2.5 text-xs text-[#6b6257] space-y-1.5">
              <p>Nenhuma opção aceita encontrada.</p>
              {renderEmpty && draftQuery !== null && renderEmpty(draftQuery)}
            </div>
          ) : (
            filteredOptions.map((option, index) => {
              const isSelected = option.value === value;
              const isHighlighted = index === highlightedIndex;
              return (
                <button
                  key={option.value}
                  type="button"
                  role="option"
                  aria-selected={isSelected}
                  onMouseDown={(e) => {
                    e.preventDefault();
                    selectOption(option.value);
                  }}
                  onMouseEnter={() => setHighlightedIndex(index)}
                  className={`flex w-full items-center justify-between gap-2 rounded-xl px-3 py-2 text-left text-sm transition-colors cursor-pointer ${
                    isSelected
                      ? "bg-[#eef2e2] font-semibold text-[#241d18]"
                      : isHighlighted
                        ? "bg-[#f5f1e8] text-[#241d18]"
                        : "text-[#241d18] hover:bg-[#f5f1e8]"
                  }`}
                >
                  <span className="truncate">{option.label}</span>
                  <span className="flex shrink-0 items-center gap-1.5">
                    {option.hint && (
                      <span className="text-[11px] text-[#6b6257]">
                        {option.hint}
                      </span>
                    )}
                    {isSelected && (
                      <i
                        className="fa-solid fa-check text-xs text-[#5e642c]"
                        aria-hidden="true"
                      />
                    )}
                  </span>
                </button>
              );
            })
          )}
        </div>
      )}
    </div>
  );
}
