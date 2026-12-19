import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import StaffNewVariantPage from "../pages/StaffNewVariantPage/StaffNewVariantPage";

const managerRoutes = [
  {
    path: "staff/room-types/:roomTypeID/variants/new",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.manager}
        page={<StaffNewVariantPage />}
      />
    ),
  },
];

export default managerRoutes;
