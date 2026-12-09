import { useState } from "react";
import "/styles/styles.css?url";
import Button from "./components/Button/Button";
import { AuthProvider } from "./contexts/AuthContext";
import "./App.css";
import Layout from "./Layout/Layout";
import Header from "./components/Header/Header";
import {router} from "./router/router";
import { RouterProvider } from "react-router";


function App() {
  const [count, setCount] = useState(0);

  return (
    <AuthProvider>
      <RouterProvider router={router}/>
    </AuthProvider>
  );
}

export default App;
