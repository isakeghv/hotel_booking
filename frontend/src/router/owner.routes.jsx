import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import OwnerPage from "../pages/OwnerPage/OwnerPage";
import Permissions from "./permissions";

const ownerRoutes = [{
  path: "owner",
  element: (
    <ProtectedPaths.permission
      allow={Permissions.owner}
      page={<OwnerPage />}
    />
  ),
}];

export default ownerRoutes;