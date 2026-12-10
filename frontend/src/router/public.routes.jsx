import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import EmployeePage from "../pages/EmployeePage/EmployeePage";
import Home from "../pages/Home/Home";

const publicRoutes = [
  {
    index: true,
    element: <Home />,
  },
];

export default publicRoutes;
