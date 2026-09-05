/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: {
          950: '#0f1c17',
          900: '#163027',
          800: '#1d3f33',
          700: '#2a5646'
        },
        copper: {
          400: '#d4a574',
          500: '#c4894a',
          600: '#a66c32'
        },
        parchment: {
          50: '#f7f3ea',
          100: '#efe6d4',
          200: '#e2d3b5'
        }
      },
      fontFamily: {
        display: ['"Fraunces"', 'Georgia', 'serif'],
        sans: ['"Source Sans 3"', 'system-ui', 'sans-serif']
      }
    }
  },
  plugins: []
}
