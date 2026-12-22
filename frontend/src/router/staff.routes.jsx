import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import StaffRoomTypePage from "../pages/StaffRoomTypePage/StaffRoomTypePage";
import StaffViewExtrasPage from "../pages/StaffViewExtrasPage/StaffViewExtrasPage";
import StaffViewUsersPage from "../pages/StaffViewUsersPage/StaffViewUsersPage";

const staffRoutes = [
  {
    path: "staff/room-types/:roomTypeID",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.staff}
        page={<StaffRoomTypePage />}
      />
    ),
  },
  {
    path: "staff/extras",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.staff}
        page={<StaffViewExtrasPage />}
      />
    ),
  },
  {
    path: "/staff/users",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.staff}
        page={<StaffViewUsersPage />}
      />
    ),
  },
];

export default staffRoutes;
