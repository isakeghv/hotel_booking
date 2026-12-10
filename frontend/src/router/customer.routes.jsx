import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import CustomerPage from "../pages/CustomerPage/CustomerPage";

const customerRoutes = [{
  path: "customer",
  element: (
    <ProtectedPaths.permission
      allow={Permissions.customer}
      page={<CustomerPage />}
    />
  ),
}];

export default customerRoutes;