export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        material: {
          primary: "#1e88e5",
          secondary: "#f50057",
          surface: "#ffffff",
          background: "#f8fafc",
          onSurface: "#111827",
          outline: "#cbd5e1",
          shadow: "rgba(15, 23, 42, 0.08)"
        }
      }
    }
  },
  plugins: []
};
