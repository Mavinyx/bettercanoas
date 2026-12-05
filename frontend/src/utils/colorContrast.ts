export interface ContrastColors {
  backgroundColor: string;
  color: string;
  borderColor: string;
}

function parseHexRgb(hex: string): [number, number, number] | null {
  const clean = hex.replace("#", "").trim();
  if (clean.length === 3) {
    const r = parseInt(clean[0] + clean[0], 16);
    const g = parseInt(clean[1] + clean[1], 16);
    const b = parseInt(clean[2] + clean[2], 16);
    return [r, g, b];
  }
  if (clean.length === 6) {
    const r = parseInt(clean.slice(0, 2), 16);
    const g = parseInt(clean.slice(2, 4), 16);
    const b = parseInt(clean.slice(4, 6), 16);
    return [r, g, b];
  }
  return null;
}

function relativeLuminance([r, g, b]: [number, number, number]): number {
  const toLinear = (c: number) => {
    const s = c / 255;
    return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
  };
  return 0.2126 * toLinear(r) + 0.7152 * toLinear(g) + 0.0722 * toLinear(b);
}

export function getBadgeContrast(hex: string): ContrastColors {
  const rgb = parseHexRgb(hex);
  if (!rgb) {
    return {
      backgroundColor: "#3c5759",
      color: "#ffffff",
      borderColor: "#2b4042",
    };
  }

  const lum = relativeLuminance(rgb);
  const useDarkText = lum > 0.42;

  return {
    backgroundColor: hex,
    color: useDarkText ? "#192524" : "#ffffff",
    borderColor: useDarkText ? "rgba(25, 37, 36, 0.28)" : "rgba(255, 255, 255, 0.35)",
  };
}
