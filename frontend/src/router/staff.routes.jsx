import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import EmployeePage from "../pages/EmployeePage/EmployeePage";

const staffRoutes = [{
  path: "employee",
  element: (
    <ProtectedPaths.permission
      allow={Permissions.staff}
      page={<EmployeePage />}
    />
  ),
}];

export default staffRoutes;