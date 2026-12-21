import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import StaffNewVariantPage from "../pages/StaffNewVariantPage/StaffNewVariantPage";
import StaffViewVariant from "../pages/StaffViewVariant/StaffViewVariant";
import CreateExtraPage from "../pages/CreateExtraPage/CreateExtraPage";

const managerRoutes = [
  {
    path: "staff/room-types/:roomTypeID/variants/new",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.manager}
        page={<StaffNewVariantPage />}
      />
    ),
  },{
    path: "staff/room-types/:roomTypeID/variants/:variantID",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.manager}
        page={<StaffViewVariant />}
      />
    ),
  },{
    path: "staff/extras/create",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.manager}
        page={<CreateExtraPage />}
      />
    ),
  },
];

export default managerRoutes;
