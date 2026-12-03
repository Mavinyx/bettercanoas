/** @type {import('tailwindcss').Config} */
import daisyui from 'daisyui';

export default {
  content: [
    './index.html',
    './src/**/*.{js,ts,jsx,tsx}',
  ],
  theme: {
    extend: {
      colors: {
        'custom-primary': 'var(--primary)',
        'custom-secondary': 'var(--secondary)',
        'custom-default': 'var(--default)',
        'custom-tertiary': 'var(--tertiary)',
        'custom-quaternary': 'var(--quaternary)',
        'custom-quinary': 'var(--quinary)',
        'custom-olive': 'var(--olive)',
      },
      fontFamily: {
        editorial: ['"Fraunces"', 'Georgia', 'serif'],
        sans: ['"Plus Jakarta Sans"', 'system-ui', 'sans-serif'],
      },
    },
  },
  plugins: [daisyui],
  daisyui: {
    themes: [
      {
        tema: {
          primary: '#5e642c',
          secondary: '#dfdec8',
          accent: '#5e642c',
          neutral: '#241d18',
          'base-100': '#faf8f3',
          'base-200': '#f5f1e8',
          'base-300': '#e2dcce',
          info: '#5e642c',
          success: '#5e642c',
          warning: '#b45309',
          error: '#991b1b',
        },
      },
    ],
    darkTheme: 'light',
  },
};
