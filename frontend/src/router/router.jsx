import { createBrowserRouter} from "react-router";
import Layout from "../Layout/Layout";
import Home from "../pages/Home/Home";
import SignIn from "../pages/SignIn/SignIn";
import ProtectedPaths from "./ProtectedPaths";
import customerRoutes from "./customer.routes";
import staffRoutes from "./staff.routes";
import managerRoutes from "./manager.routes";
import ownerRoutes from "./owner.routes";
import signedOutPaths from "./signedOut.routes";
import publicRoutes from "./public.routes";
import NotFound from "../pages/NotFound/NotFound";

export const router = createBrowserRouter([
  {
    path: "/",
    element: <Layout />,
    children: [
      ...publicRoutes,
      ...signedOutPaths,
      ...ownerRoutes,
      ...managerRoutes,
      ...staffRoutes,
      ...customerRoutes,
      // TODO : Add 404 page
      {
        path: "*",
        element: <NotFound />
      }
    ],
  },
]);
