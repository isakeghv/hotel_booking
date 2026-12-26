import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import StaffRoomTypePage from "../pages/StaffRoomTypePage/StaffRoomTypePage";
import StaffViewExtrasPage from "../pages/StaffViewExtrasPage/StaffViewExtrasPage";
import StaffViewUsersPage from "../pages/StaffViewUsersPage/StaffViewUsersPage";
import StaffViewSingleUserPage from "../pages/StaffViewSingleUserPage/StaffViewSingleUserPage";
import StaffViewSingleUserBookingPage from "../pages/StaffViewSingleUserBookingPage/StaffViewSingleUserBookingPage";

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
  {
    path: "/staff/users/:userID",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.staff}
        page={<StaffViewSingleUserPage /> }
      />
    ),
  },
  {
    path: "/staff/users/:userID/bookings/:bookingID",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.staff}
        page={<StaffViewSingleUserBookingPage /> }
      />
    ),
  },
];

export default staffRoutes;
