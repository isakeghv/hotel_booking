import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import StaffRoomTypePage from "../pages/StaffRoomTypePage/StaffRoomTypePage";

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
];

export default staffRoutes;
