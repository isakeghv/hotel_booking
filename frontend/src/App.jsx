import { useState } from "react";
import Button from "./components/Button/Button";
import { AuthProvider } from "./contexts/AuthContext";
import "./App.css";
import Header from "./components/Header/Header";
import { router } from "./router/router";
import { RouterProvider } from "react-router";
import { CartProvider } from "./contexts/CartContext";

function App() {
  return (
    <AuthProvider>
      <CartProvider>
        <RouterProvider router={router} />
      </CartProvider>
    </AuthProvider>
  );
}

export default App;
