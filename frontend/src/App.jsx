import { useState } from "react";
import Button from "./components/Button/Button";
import { AuthProvider } from "./contexts/AuthContext";
import "./App.css";
import Header from "./components/Header/Header";
import {router} from "./router/router";
import { RouterProvider } from "react-router";


function App() {

  return (
    <AuthProvider>
      <RouterProvider router={router}/>
    </AuthProvider>
  );
}

export default App;
