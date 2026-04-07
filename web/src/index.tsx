// src/index.tsx
import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App'; // This will now correctly pick up App.tsx since App.js is gone

const root = ReactDOM.createRoot(
  document.getElementById('root') as HTMLElement
);

root.render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);