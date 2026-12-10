import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import ManagerPage from "../pages/ManagerPage/ManagerPage";

const managerRoutes = [{
  path: "manager",
  element: (
    <ProtectedPaths.permission
      allow={Permissions.manager}
      page={<ManagerPage />}
    />
  ),
}];

export default managerRoutes;
