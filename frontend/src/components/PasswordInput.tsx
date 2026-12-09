import { useState } from "react";

export const AUTH_INPUT_CLASS =
  "input input-bordered w-full rounded-xl border-[#d5cebe] bg-[#f5f1e8] text-[#241d18] placeholder:text-[#6b6257] transition-colors focus:border-[#5e642c] focus:bg-[#faf8f3] focus:outline-none";

interface PasswordInputProps {
  id: string;
  value: string;
  onChange: (value: string) => void;
  placeholder?: string;
  disabled?: boolean;
  autoComplete?: string;
}

export default function PasswordInput({
  id,
  value,
  onChange,
  placeholder = "Digite sua senha",
  disabled = false,
  autoComplete,
}: PasswordInputProps) {
  const [showPassword, setShowPassword] = useState(false);

  return (
    <div className="relative">
      <input
        id={id}
        type={showPassword ? "text" : "password"}
        className={`${AUTH_INPUT_CLASS} pr-11`}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder}
        disabled={disabled}
        autoComplete={autoComplete}
      />
      <button
        type="button"
        onClick={() => setShowPassword((prev) => !prev)}
        disabled={disabled}
        aria-label={showPassword ? "Ocultar senha" : "Mostrar senha"}
        aria-pressed={showPassword}
        className="absolute right-2.5 top-1/2 -translate-y-1/2 rounded-lg p-1.5 text-[#6b6257] transition-colors hover:text-[#241d18] focus-visible:outline-2 focus-visible:outline-[#5e642c] cursor-pointer disabled:opacity-50"
      >
        <i
          className={showPassword ? "fa-solid fa-eye-slash" : "fa-solid fa-eye"}
          aria-hidden="true"
        />
      </button>
    </div>
  );
}
